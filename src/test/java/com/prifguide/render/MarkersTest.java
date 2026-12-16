package com.prifguide.render;

import java.util.List;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarkersTest {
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
