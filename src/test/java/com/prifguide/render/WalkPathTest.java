package com.prifguide.render;

import java.util.List;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static net.runelite.api.CollisionDataFlag.*;
import static org.junit.jupiter.api.Assertions.*;

class WalkPathTest {
    private final WalkPath path = new WalkPath();
    private final int[][] flags = new int[9][9];
    private WorldPoint pt(int x, int y) { return new WorldPoint(100 + x, 200 + y, 0); }
    private List<WorldPoint> route(int x, int y) { return path.find(flags, 100, 200, pt(1, 1), pt(x, y)); }

    @Test void shortDiagonalAndOppositeWall() {
        assertEquals(List.of(pt(2, 2), pt(3, 3)), route(3, 3));
        flags[2][2] = BLOCK_MOVEMENT_SOUTH_WEST;
        assertTrue(route(3, 3).size() > 2);
    }

    @Test void canRouteAroundButNeverCutCorners() {
        for (int y = 0; y < 7; y++) flags[2][y] = BLOCK_MOVEMENT_WEST;
        List<WorldPoint> around = route(6, 1);
        assertEquals(pt(6, 1), around.get(around.size() - 1));
        assertTrue(around.contains(pt(2, 7)));
        flags[2][7] = flags[2][8] = BLOCK_MOVEMENT_WEST;
        assertTrue(route(6, 1).isEmpty());
    }

    @Test void blockedObjectApproachesAdjacentTile() {
        flags[4][4] = BLOCK_MOVEMENT_OBJECT;
        List<WorldPoint> approach = route(4, 4);
        assertFalse(approach.contains(pt(4, 4)));
        assertEquals(1, approach.get(approach.size() - 1).distanceTo(pt(4, 4)));
    }

    @Test void refusesOffSceneOrOtherPlane() {
        assertTrue(route(1, 1).isEmpty());
        assertTrue(route(-1, 2).isEmpty());
        assertTrue(route(3, 9).isEmpty());
        assertTrue(path.find(flags, 100, 200, pt(1, 1), pt(5, 5).dz(1)).isEmpty());
    }
}
