package com.prifguide.render.ui;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ThemeTest {
    @Test void highlightingHandlesMissingShapesAndPreservesTheOriginalContext() {
        BufferedImage image = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D source = image.createGraphics();
        source.setColor(Theme.TEXT);
        Graphics2D g = Theme.copy(source);
        try {
            g.setStroke(new BasicStroke(2));
            Theme.highlight(g, new Rectangle(4, 4, 16, 16), Theme.INK, Theme.MINT);
            Theme.highlight(g, null, Theme.PANEL, Theme.GOLD);
            assertEquals(Theme.MINT.getRGB(), image.getRGB(4, 10));
            assertEquals(Theme.INK.getRGB(), image.getRGB(10, 10));
            assertEquals(0, image.getRGB(0, 0));
            assertEquals(Theme.TEXT, source.getColor());
        } finally {
            g.dispose();
            source.dispose();
        }
    }
}
