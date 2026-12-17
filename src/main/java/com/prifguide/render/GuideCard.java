package com.prifguide.render;

import com.prifguide.quest.QuestItem;
import com.prifguide.render.ui.CardRenderer;
import com.prifguide.render.ui.CardRow;
import com.prifguide.render.ui.CardRow.Meter;
import com.prifguide.render.ui.CardRow.Text;
import com.prifguide.render.ui.GlassTheme;
import com.prifguide.render.ui.Glyph;
import com.prifguide.render.ui.OverlayStyle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import static com.prifguide.render.ui.Theme.*;

/** Arrange a walkthrough snapshot without changing the route or its progress. */
final class GuideCard {
    static final int SIDEBAR_WIDTH = 213;
    static final int HUD_ITEM_LIMIT = 4;
    private final CardRenderer renderer;
    private final boolean sidebar;
    private OverlayStyle sidebarStyle = OverlayStyle.DEFAULT;

    static GuideCard hud() { return new GuideCard(false); }
    static GuideCard sidebar() { return new GuideCard(true); }

    private GuideCard(boolean sidebar) {
        this.sidebar = sidebar;
        renderer = sidebar ? new CardRenderer(SIDEBAR_WIDTH, CardRenderer.Surface.INSET)
            : new CardRenderer(264, CardRenderer.Surface.OVERLAY);
    }

    BufferedImage render(View view) {
        return render(view, false);
    }

    BufferedImage render(View view, boolean sidebarOpen) {
        return render(view, view == null ? GlassTheme.TIDE : view.style.theme, sidebarOpen);
    }

    BufferedImage render(View view, GlassTheme theme) {
        return render(view, theme, false);
    }

    private BufferedImage render(View view, GlassTheme theme, boolean sidebarOpen) {
        if (view == null || (!sidebar && !view.show.contains(Display.HUD))) return renderer.render(List.of());
        if (sidebar) sidebarStyle = sidebarStyle.withTheme(theme);
        OverlayStyle style = sidebar ? sidebarStyle : view.style.withTheme(theme);
        return renderer.render(rows(view, style, sidebarOpen), style);
    }

    List<CardRow> rows(View view, OverlayStyle style, boolean sidebarOpen) {
        boolean glassHud = !sidebar && !style.textOnly;
        boolean pearl = glassHud && style.theme == GlassTheme.PEARL;
        boolean prism = glassHud && style.theme == GlassTheme.PRISM;
        boolean compact = (pearl || prism) && sidebarOpen;
        int smallLine = style.small.getSize() + 4;
        List<CardRow> rows = new ArrayList<>(10 + view.meters.size());
        boolean spell = !view.followingQuest && view.step == view.selected && "mtaSpell".equals(view.step.id);
        String context = view.followingQuest ? "Quest Helper" : sidebar ? "Current step"
            : spell ? "Mage Training Arena" : view.step.group.title;
        String title = spell && glassHud ? "Bones to Peaches" : view.title;
        rows.add(new CardRow.Heading(context.toUpperCase(Locale.ROOT), title, spell ? Glyph.PEACH : Glyph.COMPASS));
        if (pearl) rows.add(CardRow.BREAK);
        if (sidebar || (!compact && view.show.contains(Display.INSTRUCTION)))
            rows.add(new Text(view.instruction, style.body, TEXT, style.body.getSize() + 4));
        if (view.warning != null) rows.add(new Text(view.warning, style.small, WARN, smallLine));
        Text destination = view.bearing == null ? null : new Text(view.bearing, style.small, MINT, smallLine, Glyph.PATH);
        if (destination != null && !pearl && !prism) rows.add(destination);

        // The full readings stay in the sidebar. Missing readings are never treated as completed.
        List<Meter> rings = new ArrayList<>(4);
        if (prism) {
            for (Meter meter : view.meters) if (meter.shortLabel != null) rings.add(meter);
            if (rings.size() > 1) rows.add(new CardRow.Rings(rings));
        }
        for (Meter meter : view.meters) {
            if (pearl && meter.fraction >= 1) continue;
            if (rings.size() > 1 && meter.shortLabel != null) continue;
            rows.add(meter);
        }
        if (view.tripInfo != null) rows.add(new Text(view.tripInfo, style.small, SOFT, smallLine));
        if (view.supplies != null) rows.add(new Text(view.supplies, style.small, SOFT, smallLine));
        if (!view.questItems.isEmpty()) questItems(rows, view.questItems, style);
        if (destination != null && (pearl || prism)) {
            rows.add(CardRow.BREAK);
            rows.add(destination);
        }
        return rows;
    }

    private void questItems(List<CardRow> rows, List<QuestItem> items, OverlayStyle style) {
        int line = style.small.getSize() + 4;
        int count = sidebar ? items.size() : Math.min(HUD_ITEM_LIMIT, items.size());
        if (count < items.size()) {
            // Keep this step first and surface missing supplies before satisfied ones.
            items = new ArrayList<>(items);
            items.sort(Comparator.comparing((QuestItem item) -> item.scope).thenComparing(item -> item.status));
        }
        QuestItem.Scope previous = null;
        for (int i = 0; i < count; i++) {
            QuestItem item = items.get(i);
            if (previous != item.scope) {
                rows.add(new Text(itemHeading(item.scope), style.small, TEXT, line));
                previous = item.scope;
            }
            switch (item.status) {
                case MET: rows.add(new Text("✓  " + item.label, style.small, MINT, line)); break;
                case MISSING: rows.add(new Text("○  " + item.label, style.small, GOLD, line)); break;
                case UNKNOWN: rows.add(new Text("•  " + item.label, style.small, SOFT, line)); break;
            }
        }
        if (count < items.size())
            rows.add(new Text("+" + (items.size() - count) + " more in sidebar", style.small, SOFT, line));
    }

    static String itemHeading(QuestItem.Scope scope) {
        return scope == QuestItem.Scope.STEP ? "Required now"
            : scope == QuestItem.Scope.SECTION ? "Section items" : "Quest items";
    }
}
