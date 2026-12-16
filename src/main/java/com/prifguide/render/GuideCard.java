package com.prifguide.render;

import com.prifguide.render.ui.CardRenderer;
import com.prifguide.render.ui.CardRow;
import com.prifguide.render.ui.CardRow.Text;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import static com.prifguide.render.ui.Theme.*;

/** Adapts walkthrough content to the same card layout on both surfaces. */
final class GuideCard {
    static final int SIDEBAR_WIDTH = 213;
    private final CardRenderer renderer;
    private final boolean sidebar;

    static GuideCard hud() { return new GuideCard(264, new Color(15, 25, 31, 229), false); }
    static GuideCard sidebar() { return new GuideCard(SIDEBAR_WIDTH, PANEL, true); }

    private GuideCard(int width, Color background, boolean sidebar) {
        renderer = new CardRenderer(width, background);
        this.sidebar = sidebar;
    }

    BufferedImage render(View view) {
        if (view == null || (!sidebar && !view.show.contains(Display.HUD))) return renderer.render(List.of());

        List<CardRow> rows = new ArrayList<>(7 + view.meters.size());
        rows.add(new Text(view.step.group.title.toUpperCase(Locale.ROOT), SMALL, MINT, 14));
        rows.add(new Text(view.step.title, TITLE, TEXT, 19));
        if (sidebar || view.show.contains(Display.INSTRUCTION))
            rows.add(new Text(view.step.instruction, BODY, TEXT, 17));
        if (view.warning != null) rows.add(new Text(view.warning, SMALL, WARN, 15));
        if (view.bearing != null) rows.add(new Text(view.bearing, SMALL, MINT, 15));
        rows.addAll(view.meters);
        if (view.tripInfo != null) rows.add(new Text(view.tripInfo, SMALL, SOFT, 15));
        if (view.supplies != null) rows.add(new Text(view.supplies, SMALL, SOFT, 15));
        return renderer.render(rows);
    }
}
