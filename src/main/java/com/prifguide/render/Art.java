package com.prifguide.render;

import com.prifguide.render.ui.Controls;
import com.prifguide.render.ui.GlassTheme;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;
import static com.prifguide.render.ui.Theme.*;

/** Prif Guide artwork for the sidebar, toolbar and world map. */
public final class Art {
    private Art() {}

    public static BufferedImage icon() {
        BufferedImage i = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = i.createGraphics();
        prepare(g);
        g.setColor(INK);
        g.fillOval(1, 1, 22, 22);
        g.setColor(MINT);
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(2, 2, 20, 20);
        g.fillPolygon(new int[]{4, 11, 16}, new int[]{17, 6, 17}, 3);
        g.setColor(GOLD);
        g.fillPolygon(new int[]{11, 16, 21}, new int[]{17, 10, 17}, 3);
        g.dispose();
        return i;
    }

    static final class Header extends JComponent {
        private final GlassTheme theme;
        private final String title;
        private final int done, total;

        Header(GlassTheme theme, String title, int done, int total) {
            this.theme = theme;
            this.title = title;
            this.done = done;
            this.total = total;
        }

        @Override public Dimension getPreferredSize() {
            return new Dimension(GuideCard.SIDEBAR_WIDTH, total == 0 ? 37 : 66);
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = copy(graphics);
            try {
                int w = getWidth(), size = 43;
                boolean ring = total > 0 && theme == GlassTheme.PRISM;
                int right = w - (ring ? size + 10 : 6);
                g.setColor(theme.accent);
                g.setStroke(new BasicStroke(1.65f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawPolygon(new int[]{6, 13, 20}, new int[]{24, 11, 24}, 3);
                g.drawPolyline(new int[]{15, 18, 25, 20}, new int[]{15, 12, 24, 24}, 4);
                g.setColor(theme.text);
                g.setFont(TITLE.deriveFont(17f));
                g.drawString("Prif Guide", 32, 24);
                if (total == 0) {
                    g.setFont(SMALL);
                    g.setColor(theme.accent);
                    g.drawString(title, w - 6 - g.getFontMetrics().stringWidth(title), 23);
                    return;
                }
                Controls.fitText(g, title, TITLE, 6, right - 6, 43, false);
                double fraction = (double) done / total;
                if (ring) {
                    theme.ring(g, w - size - 4, 10, size, fraction, theme.accent);
                    g.setColor(theme.text);
                    Controls.fitText(g, Math.round(100 * fraction) + "%", SMALL, w - size - 4, size, 32, true);
                } else {
                    g.setColor(theme.edge);
                    g.fillRoundRect(6, 57, w - 12, 4, 4, 4);
                    g.setColor(theme.accent);
                    g.fillRoundRect(6, 57, (int) Math.round((w - 12) * fraction), 4, 4, 4);
                    g.setFont(SMALL);
                    String count = done + " / " + total;
                    g.drawString(count, right - g.getFontMetrics().stringWidth(count), 23);
                }
            } finally { g.dispose(); }
        }
    }
}
