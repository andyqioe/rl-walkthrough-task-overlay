package com.prifguide.quest;

import com.prifguide.data.Waypoint;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.regex.Pattern;
import net.runelite.api.Client;
import net.runelite.api.Quest;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.util.Text;

/** Read active guidance across the Plugin Hub class loader. */
public final class QuestHelperBridge {
    public static final String PLUGIN = "com.questhelper.QuestHelperPlugin";
    private static final Set<String> GETTERS = Set.of("getQuestManager", "getSelectedQuest", "getCurrentStep", "getActiveStep",
        "getDisplayedQuestName", "getOverlayText", "getText", "getWorldTooltipText",
        "getDefinedPoint", "getWorldPoint", "isInCutscene", "isAllowInCutscene",
        "getConfig", "highlightStyleNpcs", "highlightStyleObjects", "showMiniMapArrow",
        "getRequirements", "getItemRequirements", "getPanels", "getHideCondition", "getDisplayText",
        "isActualItem", "mustBeEquipped", "getLogicType", "getDisplayItemId", "getId", "getQuantity");
    private static final Pattern BREAKS = Pattern.compile("(?i)<br\\s*/?>");
    private static final Pattern SPACES = Pattern.compile("[\\s\\u00a0]+");

    // ClassValue lets RuneLite release an old plugin loader after an update. Resolve overrides
    // on a public base type when a quest supplies a package-private or anonymous subclass.
    private static final ClassValue<Map<String, Method>> API = new ClassValue<>() {
        @Override protected Map<String, Method> computeValue(Class<?> type) {
            Map<String, Method> methods = new HashMap<>();
            for (Class<?> c = type; c != null; c = c.getSuperclass()) {
                if (!Modifier.isPublic(c.getModifiers())) continue;
                for (Method method : c.getMethods()) {
                    if (supported(method) && !Modifier.isStatic(method.getModifiers())
                        && Modifier.isPublic(method.getDeclaringClass().getModifiers()))
                        methods.putIfAbsent(method.getName(), method);
                }
            }
            return Map.copyOf(methods);
        }
    };

    private static boolean supported(Method method) {
        if (method.getParameterCount() == 0) return GETTERS.contains(method.getName());
        if (method.getParameterCount() != 1) return false;
        Class<?> argument = method.getParameterTypes()[0];
        if (method.getName().equals("contains")) return argument.getName().equals("com.questhelper.steps.QuestStep");
        return argument == Client.class && (method.getName().equals("check") || method.getName().equals("shouldDisplayText"));
    }

    private final Client client;
    private final QuestItems items;

    public QuestHelperBridge(Client client) {
        this.client = client;
        items = new QuestItems(client);
    }

    /** Called only on a player selection. Use the helper instance initialized by its own plugin. */
    public static boolean start(Object plugin, Quest quest) throws ReflectiveOperationException {
        return start(plugin, quest, true);
    }

    public static boolean start(Object plugin, Quest quest, boolean allowSwitch) throws ReflectiveOperationException {
        Object manager = call(plugin, "getQuestManager");
        if (manager == null) return false;
        Object active = call(plugin, "getSelectedQuest");
        if (active != null && !allowSwitch) return false;
        Class<?> catalogue = plugin.getClass().getClassLoader().loadClass("com.questhelper.questinfo.QuestHelperQuest");
        Method lookup = catalogue.getMethod("getByName", String.class);
        Object helper = lookup.invoke(null, helperName(quest));
        if (helper == null) return false;
        if (helper == active) return true;
        // The manager switches helpers itself. Keep the walkthrough sidebar open.
        manager.getClass().getMethod("startUpQuest", lookup.getReturnType(), boolean.class)
            .invoke(manager, helper, false);
        return helper == call(plugin, "getSelectedQuest");
    }

    /** Match the sidebar's Close action. A delayed click must not stop a different helper. */
    public static boolean stop(Object plugin, String expectedName) throws ReflectiveOperationException {
        Object quest = call(plugin, "getSelectedQuest");
        if (quest == null || !questName(quest).equals(expectedName)) return false;
        Object manager = call(plugin, "getQuestManager");
        if (manager == null) return false;
        manager.getClass().getMethod("shutDownQuest", boolean.class).invoke(manager, false);
        return call(plugin, "getSelectedQuest") == null;
    }

    private static String questName(Object quest) throws ReflectiveOperationException {
        String name = clean(call(quest, "getDisplayedQuestName"));
        return name.isEmpty() ? "Active quest" : name;
    }

    // All ten RFD helpers share the parent ID. The game reports each branch separately.
    private static String helperName(Quest quest) {
        switch (quest) {
            case RECIPE_FOR_DISASTER__ANOTHER_COOKS_QUEST: return "RFD - Start";
            case RECIPE_FOR_DISASTER__CULINAROMANCER: return "RFD - Finale";
            default: return quest.getName().replace("Recipe for Disaster - ", "RFD - ");
        }
    }

    public static QuestGuidance read(Object plugin) throws ReflectiveOperationException {
        return new QuestHelperBridge(null).read(plugin, true);
    }

    public QuestGuidance read(Object plugin, boolean includeItems) throws ReflectiveOperationException {
        Object quest = call(plugin, "getSelectedQuest");
        if (quest == null || !includeItems) items.clear();
        if (quest == null) return null;
        Object root = call(quest, "getCurrentStep");
        Object step = call(root, "getActiveStep");
        // A conditional helper may have no active leaf between steps. Keep Stop available
        // and clear the previous target until Quest Helper supplies the next one.
        String name = questName(quest);
        String action = instruction(step);
        String instruction = action;
        // A conditional step can add context above the active instruction.
        if (root != step) {
            String context = lines(call(root, "getText"));
            if (instruction.isEmpty()) instruction = context;
            else if (!context.isEmpty() && !instruction.startsWith(context)) instruction = context + " " + instruction;
        }
        if (instruction.isEmpty()) instruction = "See Quest Helper for this step.";
        boolean cutscene = Boolean.TRUE.equals(call(plugin, "isInCutscene"))
            && !Boolean.TRUE.equals(call(step, "isAllowInCutscene"));
        QuestEntity entity = cutscene ? null : QuestEntity.find(client, plugin, step);
        Waypoint waypoint = cutscene ? null : target(step, name, entity);
        return new QuestGuidance(name, instruction, action, waypoint, entity,
            includeItems ? items.read(quest, root, step) : List.of());
    }

    private Waypoint target(Object step, String name, QuestEntity entity) throws ReflectiveOperationException {
        Object point = call(step, "getDefinedPoint");
        Object tile = call(point == null ? step : point, "getWorldPoint");
        WorldPoint world = tile instanceof WorldPoint ? (WorldPoint) tile : null;
        if (world == null || world.getX() <= 0 || world.getY() <= 0 || world.getX() >= 16384 || world.getY() >= 16384
            || world.getPlane() < 0 || world.getPlane() > 3) {
            if (entity == null) return null;
            // Some NPC and object steps have no fixed map point at all.
            world = client.getTopLevelWorldView().isInstance() ? WorldPoint.fromLocalInstance(client,
                entity.npc != null ? entity.npc.getLocalLocation() : entity.object.getLocalLocation()) : entity.tile;
        }
        String tooltip = clean(call(step, "getWorldTooltipText"));
        String label = !tooltip.isEmpty() && tooltip.length() <= 32 ? tooltip : name;
        return Waypoint.at(label.length() > 36 ? "Quest target" : label, world);
    }

    private static String instruction(Object step) throws ReflectiveOperationException {
        String overlay = lines(call(step, "getOverlayText"));
        return overlay.isEmpty() ? lines(call(step, "getText")) : overlay;
    }

    private static String lines(Object value) {
        if (!(value instanceof Iterable<?>)) return clean(value);
        StringJoiner text = new StringJoiner(" ");
        for (Object line : (Iterable<?>) value) {
            String part = clean(line);
            if (!part.isEmpty()) text.add(part);
        }
        return text.toString();
    }

    static String clean(Object value) {
        if (!(value instanceof String)) return "";
        String text = Text.removeTags(BREAKS.matcher((String) value).replaceAll(" "));
        return SPACES.matcher(text).replaceAll(" ").trim();
    }

    static Object call(Object source, String name, Object... args) throws ReflectiveOperationException {
        if (source == null) return null;
        Method method = API.get(source.getClass()).get(name);
        return method == null ? null : method.invoke(source, args);
    }
}
