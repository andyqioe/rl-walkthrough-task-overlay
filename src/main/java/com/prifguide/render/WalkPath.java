package com.prifguide.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import net.runelite.api.CollisionData;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import static net.runelite.api.CollisionDataFlag.*;

/** Find the shortest walk across the loaded collision grid, including the local leg of distant trips. */
final class WalkPath {
    private static final int[] DX = {0, 1, 0, -1, 1, 1, -1, -1};
    private static final int[] DY = {1, 0, -1, 0, 1, -1, -1, 1};
    private static final int[] MASK = {
        BLOCK_MOVEMENT_NORTH, BLOCK_MOVEMENT_EAST, BLOCK_MOVEMENT_SOUTH, BLOCK_MOVEMENT_WEST,
        BLOCK_MOVEMENT_NORTH_EAST, BLOCK_MOVEMENT_SOUTH_EAST, BLOCK_MOVEMENT_SOUTH_WEST, BLOCK_MOVEMENT_NORTH_WEST
    };
    private static final int UNLOADED = 0x1000000;
    private static final int BORDER = 0xffffff;
    private static final int BLOCKED = BLOCK_MOVEMENT_FULL | UNLOADED;
    private int[] queue = new int[0], parent = new int[0];

    /** Both endpoints must use the current scene's coordinates, including in instances. */
    List<WorldPoint> find(WorldView world, WorldPoint start, WorldPoint goal) {
        return find(world, start, goal, List::of);
    }

    List<WorldPoint> find(WorldView world, WorldPoint start, WorldPoint goal, Supplier<List<WorldPoint>> directions) {
        if (world == null || start == null || goal == null) return List.of();
        int plane = world.getPlane();
        if (plane < 0 || plane != start.getPlane() || plane != goal.getPlane()) return List.of();
        CollisionData[] maps = world.getCollisionMaps();
        if (maps == null || maps.length <= plane || maps[plane] == null) return List.of();
        return find(maps[plane].getFlags(), world.getBaseX(), world.getBaseY(), start, goal, directions);
    }

    List<WorldPoint> find(int[][] flags, int baseX, int baseY, WorldPoint from, WorldPoint to) {
        return find(flags, baseX, baseY, from, to, List::of);
    }

    private List<WorldPoint> find(int[][] flags, int baseX, int baseY, WorldPoint from, WorldPoint to,
                                  Supplier<List<WorldPoint>> directions) {
        if (from.equals(to) || from.getPlane() != to.getPlane() || flags == null || flags.length == 0) return List.of();
        int w = flags.length, h = flags[0].length;
        int sx = from.getX() - baseX, sy = from.getY() - baseY;
        int tx = to.getX() - baseX, ty = to.getY() - baseY;
        if (sx < 0 || sx >= w || sy < 0 || sy >= h) return List.of();
        // The collision grid can include unloaded squares and an impassable outer margin.
        boolean loaded = tx >= 0 && tx < w && ty >= 0 && ty < h
            && (flags[tx][ty] & UNLOADED) == 0 && flags[tx][ty] != BORDER;
        boolean blockedGoal = loaded && (flags[tx][ty] & BLOCKED) != 0;
        if (queue.length < w * h) {
            queue = new int[w * h];
            parent = new int[w * h];
        }
        Arrays.fill(parent, -1);
        int start = sx * h + sy, best = start;
        long distance = Long.MAX_VALUE;
        queue[0] = parent[start] = start;
        for (int head = 0, tail = 1; head < tail; head++) {
            int n = queue[head], x = n / h, y = n % h;
            long dx = (long) tx - x, dy = (long) ty - y;
            long d = dx * dx + dy * dy;
            if (d < distance) {
                best = n;
                distance = d;
                if (d == 0 || (d == 1 && blockedGoal)) break;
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
        // A local destination must be approachable. For a distant one the closest reachable
        // tile is only a waypoint. BFS breaks equal-distance ties in favour of fewer steps.
        if (loaded && distance > 4) return List.of();
        // A world route can leave the scene in a different direction to go around a distant
        // obstacle. Follow it only as far as the live collision map lets us walk.
        if (!loaded) {
            for (WorldPoint point : directions.get()) {
                int x = point.getX() - baseX, y = point.getY() - baseY;
                if (point.getPlane() != from.getPlane() || x < 0 || x >= w || y < 0 || y >= h
                    || parent[x * h + y] < 0) break;
                best = x * h + y;
            }
        }
        List<WorldPoint> tiles = new ArrayList<>();
        for (int n = best; n != start; n = parent[n])
            tiles.add(new WorldPoint(baseX + n / h, baseY + n % h, from.getPlane()));
        Collections.reverse(tiles);
        return tiles;
    }
}
