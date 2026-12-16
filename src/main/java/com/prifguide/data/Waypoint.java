package com.prifguide.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.runelite.api.coords.WorldPoint;

/** An approach tile plus the entities that may be highlighted nearby. */
public final class Waypoint {
    public final String label;
    public final WorldPoint tile;
    public final boolean offshore;
    public final List<Integer> objects;
    private final int[] npcs;

    private Waypoint(String label, WorldPoint tile, List<Integer> objects, int[] npcs) {
        this(label, tile, objects, npcs, false);
    }

    private Waypoint(String label, WorldPoint tile, List<Integer> objects, int[] npcs, boolean offshore) {
        this.offshore = offshore;
        this.label = Objects.requireNonNull(label);
        this.tile = Objects.requireNonNull(tile);
        if (label.isBlank() || tile.getPlane() < 0 || tile.getPlane() > 3)
            throw new IllegalArgumentException("Invalid waypoint " + label);
        this.objects = objects;
        this.npcs = npcs;
    }

    public static Waypoint at(String label, int x, int y, int plane) {
        return at(label, new WorldPoint(x, y, plane));
    }

    public static Waypoint at(String label, WorldPoint tile) {
        return new Waypoint(label, tile, List.of(), new int[0]);
    }

    public static Waypoint object(String label, int x, int y, int plane, int... ids) {
        if (ids.length == 0) throw new IllegalArgumentException("Missing object ID for " + label);
        List<Integer> objects = new ArrayList<>(ids.length);
        for (int id : ids) objects.add(id);
        return new Waypoint(label, new WorldPoint(x, y, plane), List.copyOf(objects), new int[0]);
    }

    public static Waypoint npc(String label, int x, int y, int plane, int... ids) {
        if (ids.length == 0) throw new IllegalArgumentException("Missing NPC ID for " + label);
        return new Waypoint(label, new WorldPoint(x, y, plane), List.of(), ids.clone());
    }

    /** A search area for a boat. Never draw a walking path across water. */
    public static Waypoint sea(String label, int x, int y, int... npcs) {
        return new Waypoint(label, new WorldPoint(x, y, 0), List.of(), npcs.clone(), true);
    }

    public Waypoint onPlane(int plane) {
        return tile.getPlane() == plane ? this :
            new Waypoint(label, new WorldPoint(tile.getX(), tile.getY(), plane), objects, npcs, offshore);
    }

    public boolean hasNpcs() { return npcs.length > 0; }

    public boolean matchesNpc(int id) {
        for (int npc : npcs) if (npc == id) return true;
        return false;
    }
}
