package com.prifguide.render;

import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;

/** Resolve a map tile once per update for the bearing, minimap and collision grid. */
final class SceneTarget {
    private SceneTarget() {}

    static WorldPoint resolve(WorldView world, WorldPoint player, WorldPoint template, boolean followingQuest) {
        if (player == null || template == null) return null;
        // Previews and ordinary worlds retain distant bearings even beyond the loaded scene.
        if (world == null || !world.isInstance()) return template;
        if (!followingQuest || player.getPlane() != world.getPlane() || world.getInstanceTemplateChunks() == null)
            return null;

        WorldPoint target = null;
        for (WorldPoint tile : WorldPoint.toLocalInstance(world, template)) {
            if (tile.getPlane() != player.getPlane()) continue;
            // Repeated rooms can share a template. The nearest copy need not be the quest room.
            if (target != null) return null;
            target = tile;
        }
        return target;
    }
}
