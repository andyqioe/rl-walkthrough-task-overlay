package com.prifguide.render;

import com.prifguide.quest.QuestItem;
import com.prifguide.quest.QuestItem.Scope;
import com.prifguide.quest.QuestItem.Status;
import com.prifguide.render.ui.CardRenderer;
import com.prifguide.render.ui.CardRow;
import com.prifguide.render.ui.CardRow.Item;
import com.prifguide.render.ui.CardRow.Meter;
import com.prifguide.render.ui.CardRow.Text;
import com.prifguide.render.ui.Glyph;
import com.prifguide.render.ui.OverlayStyle;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.runelite.api.Skill;
import net.runelite.client.ui.FontManager;
import static com.prifguide.render.ui.Theme.*;

/** Client-thread presentation of the current action, remaining goals and required items. */
final class LedgerCard {
    private final CardRenderer regular = new CardRenderer(222, CardRenderer.Surface.LEDGER);
    private final CardRenderer quest = new CardRenderer(246, CardRenderer.Surface.LEDGER);
    private final LedgerIcons icons;

    LedgerCard(LedgerIcons icons) { this.icons = icons; }

    BufferedImage render(View view) {
        return (view.followingQuest ? quest : regular).render(rows(view), view.style);
    }

    List<CardRow> rows(View view) {
        OverlayStyle style = view.style;
        int smallLine = style.small.getSize() + 4;
        boolean spell = !view.followingQuest && "mtaSpell".equals(view.step.id)
            && view.step.title.equals(view.selected.title);
        String title = spell ? "Bones to Peaches" : view.title;
        Font heading = FontManager.getRunescapeBoldFont().deriveFont(style.fontSize + 3f);
        if (heading.canDisplayUpTo(title) >= 0) heading = style.title;
        List<CardRow> rows = new ArrayList<>();
        rows.add(new Text(title, heading, GOLD, heading.getSize() + 2));

        List<Meter> goals = new ArrayList<>();
        boolean roomReading = view.facts.insideRoom && view.meters.stream()
            .anyMatch(m -> m.shortLabel != null && m.known && m.fraction < 1);
        // A room only reports its own points. In the lobby keep unreadable balances as dashes.
        for (Meter m : view.meters) {
            if (m.shortLabel != null && m.fraction < 1 && (m.known || !roomReading)) goals.add(m);
        }
        for (Meter m : view.meters) {
            if (m.shortLabel == null && m.fraction < 1) goals.add(m);
        }
        boolean unlocked = spell && view.facts.peaches;
        if (view.show.contains(Display.INSTRUCTION) && (!spell || (!unlocked && goals.isEmpty()))) {
            String cue = nextAction(view.action);
            if (spell && view.show.contains(Display.POINTS) && view.facts.level(Skill.MAGIC) >= 60)
                cue = "Buy the spell from the Rewards Guardian.";
            rows.add(new Text(cue, style.body, TEXT, style.fontSize + 4));
        }
        if (view.warning != null) rows.add(new Text(view.warning, style.small, WARN, smallLine));
        if (unlocked) rows.add(new Text("Spell unlocked", style.body, MINT, style.fontSize + 4, Glyph.TICK));
        else rows.addAll(goals);
        if (view.tripInfo != null) rows.add(new Text(view.tripInfo, style.small, SOFT, smallLine));
        if (view.supplies != null) rows.add(new Text(view.supplies, style.small, SOFT, smallLine));
        if (view.bearing != null) rows.add(new Text(view.bearing, style.small, MINT, smallLine, Glyph.PATH));
        if (!view.questItems.isEmpty()) requirements(rows, view);
        return rows;
    }

    private static String nextAction(String text) {
        // Keep a complete first direction. Don't split short names such as Dr. Harlow.
        int end = text.indexOf(". ");
        if (end > 0 && end - text.lastIndexOf(' ', end) > 3) text = text.substring(0, end + 1);
        int then = text.indexOf(", then ");
        return then > 0 ? text.substring(0, then) + "." : text;
    }

    private void requirements(List<CardRow> rows, View view) {
        List<QuestItem> items = new ArrayList<>();
        for (QuestItem item : view.questItems) {
            if (item.scope == Scope.QUEST && (!view.show.contains(Display.QUEST_WIDE)
                || item.status == Status.UNKNOWN && item.itemId < 0 && item.quantity == 0)) continue;
            items.add(item);
        }
        items.sort(Comparator.comparing((QuestItem item) -> item.scope).thenComparing(item -> item.status));
        int count = Math.min(GuideCard.HUD_ITEM_LIMIT, items.size());
        for (int i = 0; i < count; i++) {
            QuestItem item = items.get(i);
            if (i == 0 || items.get(i - 1).scope != item.scope) {
                String progress = "";
                if (item.scope != Scope.QUEST) {
                    int total = 0, ready = 0;
                    for (QuestItem other : items) {
                        if (other.scope != item.scope) continue;
                        total++;
                        if (other.status == Status.MET) ready++;
                    }
                    progress = ready + " / " + total;
                }
                rows.add(new CardRow.Heading(progress, GuideCard.itemHeading(item.scope).toUpperCase(Locale.ROOT), null));
            }
            rows.add(requirement(item, view.style.fontSize + 5));
        }
        if (count < items.size()) rows.add(new Text("+" + (items.size() - count) + " more in sidebar",
            view.style.small, SOFT, view.style.small.getSize() + 4));
    }

    private Item requirement(QuestItem item, int size) {
        BufferedImage icon = icons.image(item.itemId, size);
        String name = item.name;
        // Leave long parenthetical notes on already-satisfied items in the sidebar.
        int note = name.lastIndexOf(" (");
        if (item.status == Status.MET && item.itemId >= 0 && note > 0 && name.endsWith(")")
            && name.length() - note > 18) name = name.substring(0, note);
        if (item.quantity > 1) name = View.number(item.quantity) + " × " + name;
        switch (item.status) {
            case MET: return new Item(name, item.mustBeEquipped ? "Equipped" : "Ready", Item.Mark.TICK, icon);
            case MISSING: return new Item(name, item.mustBeEquipped ? "Equip" : "Missing", Item.Mark.CIRCLE, icon);
            default: return new Item(name, "Check", Item.Mark.DOT, icon);
        }
    }
}
