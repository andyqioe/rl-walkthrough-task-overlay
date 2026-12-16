package com.prifguide.render;

import com.prifguide.render.ui.CardRenderer;
import com.prifguide.render.ui.CardRow;
import com.prifguide.render.ui.CardRow.Text;
import com.prifguide.render.ui.OverlayStyle;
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

        OverlayStyle style = sidebar ? OverlayStyle.DEFAULT : view.style;
        int smallLine = style.small.getSize() + 4;
        List<CardRow> rows = new ArrayList<>(7 + view.meters.size());
        rows.add(new Text(view.step.group.title.toUpperCase(Locale.ROOT), style.small, MINT, smallLine - 1));
        rows.add(new Text(view.step.title, style.title, TEXT, style.title.getSize() + 4));
        if (sidebar || view.show.contains(Display.INSTRUCTION))
            rows.add(new Text(view.step.instruction, style.body, TEXT, style.body.getSize() + 4));
        if (view.warning != null) rows.add(new Text(view.warning, style.small, WARN, smallLine));
        if (view.bearing != null) rows.add(new Text(view.bearing, style.small, MINT, smallLine));
        rows.addAll(view.meters);
        if (view.tripInfo != null) rows.add(new Text(view.tripInfo, style.small, SOFT, smallLine));
        if (view.supplies != null) rows.add(new Text(view.supplies, style.small, SOFT, smallLine));
        return renderer.render(rows, style);
    }
}
