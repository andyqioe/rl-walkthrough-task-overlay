package com.prifguide.quest;

import com.prifguide.quest.QuestItem.Scope;
import com.prifguide.quest.QuestItem.Status;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;
import net.runelite.api.Client;
import static com.prifguide.quest.QuestHelperBridge.clean;

/** Client-thread adapter for the optional Hub plugin. Only immutable snapshots leave this class. */
final class QuestItems {
    private static final String EQUIP = " (equip)";

    // DetailedQuestStep exposes this option as a public field without a getter.
    private static final ClassValue<Optional<Field>> HIDE = new ClassValue<>() {
        @Override protected Optional<Field> computeValue(Class<?> type) {
            try {
                return Optional.of(type.getField("hideRequirements"));
            } catch (NoSuchFieldException | SecurityException ignored) {
                return Optional.empty();
            }
        }
    };

    private final Client client;
    private Object panelStep, panel;

    QuestItems(Client client) {
        this.client = client;
    }

    void clear() {
        panelStep = panel = null;
    }

    List<QuestItem> read(Object quest, Object root, Object step) {
        Map<String, QuestItem> items = new LinkedHashMap<>();
        if (step != panelStep) clear();
        if (step != null && !hidden(step)) {
            add(items, optional(step, "getRequirements"), Scope.STEP);
            if (root != step) add(items, optional(root, "getRequirements"), Scope.STEP);
            // A section can total several steps. Use it only when the step has no item list.
            if (items.isEmpty()) add(items, section(quest, step), Scope.SECTION);
        }
        add(items, optional(quest, "getItemRequirements"), Scope.QUEST);
        return List.copyOf(items.values());
    }

    private Object section(Object quest, Object step) {
        // Many helpers construct every panel on each getPanels() call. Only match once per step.
        if (panelStep != step) {
            panelStep = step;
            for (Object candidate : entries(optional(quest, "getPanels"))) {
                if (Boolean.TRUE.equals(optional(candidate, "contains", step))) {
                    panel = candidate;
                    break;
                }
            }
        }
        Object hide = optional(panel, "getHideCondition");
        return Boolean.TRUE.equals(optional(hide, "check", client)) ? null : optional(panel, "getRequirements");
    }

    private void add(Map<String, QuestItem> items, Object requirements, Scope scope) {
        for (Object item : entries(requirements)) {
            // Step lists mix items, skills and quest conditions. Only item requirements
            // expose isActualItem(). A false value denotes a note or unspecified quantity.
            Object actual = optional(item, "isActualItem");
            if (!(actual instanceof Boolean) || Boolean.FALSE.equals(optional(item, "shouldDisplayText", client))) continue;
            String text = displayText(item);
            if (text.isEmpty()) continue;
            boolean equip = Boolean.TRUE.equals(optional(item, "mustBeEquipped"));
            if (equip && text.endsWith(EQUIP)) text = text.substring(0, text.length() - EQUIP.length());
            String label = equip ? text + EQUIP : text;
            if (items.containsKey(label)) continue;
            Object met = Boolean.TRUE.equals(actual) ? optional(item, "check", client) : null;
            Status status = !(met instanceof Boolean) ? Status.UNKNOWN : (boolean) met ? Status.MET : Status.MISSING;
            // A combined requirement inherits its first child's ID, even for an OR choice.
            boolean single = (boolean) actual && optional(item, "getLogicType") == null
                && optional(item, "getItemRequirements") == null;
            int itemId = single ? spriteId(item) : -1;
            int quantity = single ? nonnegative(optional(item, "getQuantity"), 0) : 0;
            // Remove only the exact count reported by the helper. Keep qualifiers in the display text.
            String prefix = quantity + " x ";
            String name = quantity > 0 && text.startsWith(prefix) ? text.substring(prefix.length()) : text;
            items.put(label, new QuestItem(scope, label, status, itemId, quantity, name, equip));
        }
    }

    private static int spriteId(Object item) {
        int display = nonnegative(optional(item, "getDisplayItemId"), -1);
        return display >= 0 ? display : nonnegative(optional(item, "getId"), -1);
    }

    private static int nonnegative(Object value, int fallback) {
        return value instanceof Integer && (int) value >= 0 ? (int) value : fallback;
    }

    private static String displayText(Object item) {
        String text = clean(optional(item, "getDisplayText"));
        if (text.isEmpty()) {
            // Keep a choice of alternatives together. Its parent checks the entire group.
            String logic = String.valueOf(optional(item, "getLogicType"));
            StringJoiner parts = new StringJoiner("OR".equals(logic) ? " or " : " and ");
            for (Object child : entries(optional(item, "getItemRequirements"))) {
                String part = clean(optional(child, "getDisplayText"));
                if (!part.isEmpty()) parts.add(part);
            }
            text = parts.toString();
        }
        return text;
    }

    private static Iterable<?> entries(Object value) {
        return value instanceof Iterable<?> ? (Iterable<?>) value : List.of();
    }

    private static boolean hidden(Object step) {
        try {
            Field field = HIDE.get(step.getClass()).orElse(null);
            return field != null && field.getBoolean(step);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static Object optional(Object source, String method, Object... args) {
        try {
            return QuestHelperBridge.call(source, method, args);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // One unavailable item check must not remove the active instruction or path.
            return null;
        }
    }
}
