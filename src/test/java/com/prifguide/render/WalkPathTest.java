package com.prifguide.render;

import java.lang.reflect.Proxy;
import java.util.List;
import net.runelite.api.CollisionData;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static net.runelite.api.CollisionDataFlag.*;
import static org.junit.jupiter.api.Assertions.*;

class WalkPathTest {
    private static final WorldPoint PLAYER = new WorldPoint(97, 201, 0);
    private static final WorldPoint TEMPLATE = new WorldPoint(3202, 3291, 1);
    // RuneLite chunk at (3200, 3288, 1), rotated one quarter turn.
    private static final int ROOM = (1 << 24) | (400 << 14) | (411 << 3) | (1 << 1);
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

    @Test void ordinaryWorldKeepsDistantBearingsButOnlyRoutesInTheScene() {
        WorldView world = world(null);
        WorldPoint distant = TEMPLATE.dz(-1);
        assertEquals(distant, SceneTarget.resolve(world, PLAYER, distant, true));
        assertEquals(TEMPLATE, SceneTarget.resolve(world, PLAYER, TEMPLATE, false));
        assertNull(SceneTarget.resolve(world, PLAYER, null, true));
        assertTrue(path.find(world, PLAYER, distant).isEmpty());
        assertTrue(path.find(world, PLAYER, PLAYER.dx(3).dz(1)).isEmpty());
    }

    @Test void questTrailUsesTheRotatedRoomOnThePlayersPlane() {
        int[][][] chunks = new int[4][2][2];
        chunks[0][0][0] = chunks[1][0][0] = ROOM;
        WorldView world = world(chunks);
        WorldPoint target = SceneTarget.resolve(world, PLAYER, TEMPLATE, true);
        assertEquals(new WorldPoint(99, 205, 0), target);
        assertNull(SceneTarget.resolve(world, PLAYER, TEMPLATE, false));
        List<WorldPoint> trail = path.find(world, PLAYER, target);
        assertEquals(target, trail.get(trail.size() - 1));
        assertTrue(path.find(world, PLAYER, TEMPLATE).isEmpty());
    }

    @Test void missingOtherPlaneOrAmbiguousRoomsGiveNoSceneTarget() {
        int[][][] chunks = new int[4][2][2];
        WorldView world = world(chunks);
        assertNull(SceneTarget.resolve(world, PLAYER, TEMPLATE, true));
        chunks[1][0][0] = ROOM;
        assertNull(SceneTarget.resolve(world, PLAYER, TEMPLATE, true));
        chunks[0][0][0] = chunks[0][1][0] = ROOM;
        assertNull(SceneTarget.resolve(world, PLAYER, TEMPLATE, true));
        assertTrue(path.find(world, PLAYER, null).isEmpty());
    }

    private static WorldView world(int[][][] chunks) {
        CollisionData[] maps = {() -> new int[16][16]};
        return (WorldView) Proxy.newProxyInstance(WorldView.class.getClassLoader(), new Class<?>[]{WorldView.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "isInstance": return chunks != null;
                    case "getInstanceTemplateChunks": return chunks;
                    case "getBaseX": return 96;
                    case "getBaseY": return 200;
                    case "getPlane": return 0;
                    case "getCollisionMaps": return maps;
                    default: throw new AssertionError(method);
                }
            });
    }
}
