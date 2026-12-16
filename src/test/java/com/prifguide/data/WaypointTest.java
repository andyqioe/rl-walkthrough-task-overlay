package com.prifguide.data;

import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WaypointTest {
    @Test void keepsObjectAndNpcIdsSeparateAndImmutable() {
        int[] variants = {12, 34};
        Waypoint npc = Waypoint.npc("Merchant", 3000, 3001, 0, variants);
        Waypoint object = Waypoint.object("Chest", 3001, 3001, 0, variants);
        variants[0] = 999;
        assertTrue(npc.matchesNpc(12));
        assertFalse(npc.matchesNpc(999));
        assertTrue(npc.objects.isEmpty());
        assertFalse(object.hasNpcs());
        assertEquals(12, object.objects.get(0));
        assertThrows(UnsupportedOperationException.class, () -> object.objects.add(99));
    }

    @Test void resolvesDungeonPlaneWithoutChangingTheStoredLocation() {
        Waypoint martin = RouteSites.MARTIN.onPlane(0);
        assertEquals(new WorldPoint(3051, 4974, 0), martin.tile);
        assertTrue(martin.matchesNpc(3193));
        assertEquals(1, RouteSites.MARTIN.tile.getPlane());
        assertTrue(RouteSites.PASSAGE.onPlane(0).objects.contains(7258));
    }

    @Test void rejectsIncompleteDestinations() {
        assertThrows(IllegalArgumentException.class, () -> Waypoint.at(" ", 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> Waypoint.at("Roof", 0, 0, 4));
        assertThrows(IllegalArgumentException.class, () -> Waypoint.object("Gate", 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> Waypoint.npc("Mage", 0, 0, 0));
    }
}
