package com.prifguide.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.runelite.api.CollisionData;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import static net.runelite.api.CollisionDataFlag.*;

/** Flood the loaded collision grid only. Never invent walkable tiles beyond it or through a wall. */
final class WalkPath {
    private static final int[] DX = {0, 1, 0, -1, 1, 1, -1, -1};
    private static final int[] DY = {1, 0, -1, 0, 1, -1, -1, 1};
    private static final int[] MASK = {
        BLOCK_MOVEMENT_NORTH, BLOCK_MOVEMENT_EAST, BLOCK_MOVEMENT_SOUTH, BLOCK_MOVEMENT_WEST,
        BLOCK_MOVEMENT_NORTH_EAST, BLOCK_MOVEMENT_SOUTH_EAST, BLOCK_MOVEMENT_SOUTH_WEST, BLOCK_MOVEMENT_NORTH_WEST
    };
    private static final int BLOCKED = BLOCK_MOVEMENT_FULL | 0x1000000; // Unloaded map squares
    private int[] queue = new int[0], parent = new int[0];

    /** Both endpoints must use the current scene's coordinates, including in instances. */
    List<WorldPoint> find(WorldView world, WorldPoint start, WorldPoint goal) {
        if (world == null || start == null || goal == null || start.distanceTo(goal) > 80) return List.of();
        int plane = world.getPlane();
        if (plane < 0 || plane != start.getPlane()) return List.of();
        CollisionData[] maps = world.getCollisionMaps();
        if (maps == null || maps.length <= plane || maps[plane] == null) return List.of();
        return find(maps[plane].getFlags(), world.getBaseX(), world.getBaseY(), start, goal);
    }

    List<WorldPoint> find(int[][] flags, int baseX, int baseY, WorldPoint from, WorldPoint to) {
        if (from.equals(to) || from.getPlane() != to.getPlane() || flags == null || flags.length == 0) return List.of();
        int w = flags.length, h = flags[0].length;
        int sx = from.getX() - baseX, sy = from.getY() - baseY;
        int tx = to.getX() - baseX, ty = to.getY() - baseY;
        if (sx < 0 || sx >= w || sy < 0 || sy >= h || tx < 0 || tx >= w || ty < 0 || ty >= h) return List.of();
        if (queue.length < w * h) {
            queue = new int[w * h];
            parent = new int[w * h];
        }
        Arrays.fill(parent, -1);
        int start = sx * h + sy, best = start, distance = Integer.MAX_VALUE;
        queue[0] = parent[start] = start;
        for (int head = 0, tail = 1; head < tail; head++) {
            int n = queue[head], x = n / h, y = n % h;
            int d = (tx - x) * (tx - x) + (ty - y) * (ty - y);
            if (d < distance) {
                best = n;
                distance = d;
                if (d == 0 || (d == 1 && (flags[tx][ty] & BLOCKED) != 0)) break;
            }
            for (int k = 0; k < 8; k++) {
                int a = x + DX[k], b = y + DY[k];
                if (a < 0 || a >= w || b < 0 || b >= h || parent[a * h + b] >= 0) continue;
                if ((flags[x][y] & MASK[k]) != 0 || (flags[a][b] & (BLOCKED | MASK[k ^ 2])) != 0) continue;
                if (k >= 4) {
                    // The two adjacent tiles, and both sides of the diagonal, must allow passage.
                    int horizontal = a > x ? 1 : 3, vertical = b > y ? 0 : 2;
                    if ((flags[x][y] & (MASK[horizontal] | MASK[vertical])) != 0
                        || (flags[a][y] & (BLOCKED | MASK[horizontal ^ 2] | MASK[vertical])) != 0
                        || (flags[x][b] & (BLOCKED | MASK[vertical ^ 2] | MASK[horizontal])) != 0
                        || (flags[a][b] & (MASK[vertical ^ 2] | MASK[horizontal ^ 2])) != 0) continue;
                }
                parent[a * h + b] = n;
                queue[tail++] = a * h + b;
            }
        }
        if (distance > 4) return List.of();
        List<WorldPoint> tiles = new ArrayList<>();
        for (int n = best; n != start; n = parent[n])
            tiles.add(new WorldPoint(baseX + n / h, baseY + n % h, from.getPlane()));
        Collections.reverse(tiles);
        return tiles;
    }
}
