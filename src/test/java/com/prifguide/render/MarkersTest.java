package com.prifguide.render;

import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.render.ui.Theme;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import net.runelite.api.Point;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarkersTest {
    @Test void sceneLabelUsesOverlayFontAndCanDropItsBackground() {
        for (boolean plain : new boolean[] {false, true}) {
            BufferedImage image = new BufferedImage(240, 60, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            try {
                OverlayStyle style = new OverlayStyle(plain, 20);
                String name = "Rewards Guardian";
                Markers.drawLabel(g, name, new Point(120, 40), style);
                assertEquals(style.small, g.getFont());
                int x = 120 - g.getFontMetrics().stringWidth(name) / 2;
                assertEquals(plain ? 0 : Theme.INK.getRGB(), image.getRGB(x - 4, 31));
            } finally { g.dispose(); }
        }
    }

    @Test void minimapArrowStaysInBoundsAcrossZoomLevels() {
        for (double zoom : new double[]{2, 4, 8}) {
            assertEquals(52, 100 * zoom * Markers.pointerScale(100, zoom), 1e-9);
            assertEquals(1, Markers.pointerScale(5, zoom));
        }
    }

    @Test void adjacentPathIsVisibleUnlessTheTargetTileIsDrawn() {
        WorldPoint target = new WorldPoint(3000, 3900, 0);
        List<WorldPoint> path = List.of(target);
        assertEquals(path, Markers.pathDots(path, target, false));
        assertTrue(Markers.pathDots(path, target, true).isEmpty());
        assertEquals(path, Markers.pathDots(path, target.dx(1), true));
        assertTrue(Markers.pathDots(List.of(), target, true).isEmpty());
    }
}
