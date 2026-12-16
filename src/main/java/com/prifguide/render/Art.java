package com.prifguide.render;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import static com.prifguide.render.ui.Theme.*;

/** Prif Guide artwork for the toolbar and world map. */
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
}
