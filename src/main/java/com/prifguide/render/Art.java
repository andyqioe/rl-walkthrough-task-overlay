package com.prifguide.render;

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
        private final String chapter;
        Header(String chapter) { this.chapter = chapter; }
        @Override public Dimension getPreferredSize() { return new Dimension(GuideCard.SIDEBAR_WIDTH, 54); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = copy(graphics);
            try {
                g.setColor(EDGE);
                g.fillPolygon(new int[]{126, 168, 186, 200, 221, 221, 126}, new int[]{51, 12, 32, 20, 41, 51, 51}, 7);
                g.setColor(new Color(0x28564F));
                g.fillPolygon(new int[]{135, 178, 200, 215, 215}, new int[]{51, 26, 44, 32, 51}, 5);
                g.setColor(GOLD);
                g.fillOval(186, 7, 9, 9);
                g.setFont(SMALL);
                g.drawString("PRIF GUIDE", 6, 17);
                g.setFont(TITLE);
                g.setColor(TEXT);
                g.drawString(chapter, 6, 39);
            } finally { g.dispose(); }
        }
    }
}
