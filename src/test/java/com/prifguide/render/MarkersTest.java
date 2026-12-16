package com.prifguide.render;

import com.prifguide.render.ui.GlassTheme;
import com.prifguide.render.ui.OverlayStyle;
import java.awt.image.BufferedImage;
import java.util.List;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarkersTest {
    @Test void sceneLabelUsesOverlayThemeAndFontAndCanDropItsBackground() {
        String name = "Rewards Guardian";
        for (GlassTheme theme : GlassTheme.values()) {
            OverlayStyle style = OverlayStyle.DEFAULT.withTheme(theme).withFontSize(20);
            BufferedImage glass = Markers.labelImage(name, style);
            BufferedImage small = Markers.labelImage(name, style.withFontSize(11));
            assertTrue(small.getWidth() < glass.getWidth());
            assertTrue(small.getHeight() < glass.getHeight());
            int center = glass.getWidth() / 2;
            int opacity = glass.getRGB(center, 4) >>> 24;
            assertTrue(opacity > 0 && opacity < 255);
            assertEquals(theme.path.getRGB(), glass.getRGB(center, glass.getHeight() - 5));

            BufferedImage plain = Markers.labelImage(name, style.withTextOnly(true));
            assertTrue(plain.getHeight() < glass.getHeight());
            assertEquals(0, plain.getRGB(plain.getWidth() / 2, 0));
            assertTrue(contains(plain, theme.plainAccent.getRGB()));
        }
    }

    private static boolean contains(BufferedImage image, int rgb) {
        for (int y = 0; y < image.getHeight(); y++)
            for (int x = 0; x < image.getWidth(); x++)
                if (image.getRGB(x, y) == rgb) return true;
        return false;
    }

    @Test void minimapArrowStaysInBoundsAcrossZoomLevels() {
        for (double zoom : new double[]{2, 4, 8}) {
            assertEquals(52, 100 * zoom * Markers.pointerScale(100, zoom), 1e-9);
            assertEquals(1, Markers.pointerScale(5, zoom));
        }
    }

    @Test void skipPointersAtDestinationOrWithoutAUsableZoom() {
        assertEquals(0, Markers.pointerScale(0, 4));
        for (double zoom : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY})
            assertEquals(0, Markers.pointerScale(100, zoom));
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
