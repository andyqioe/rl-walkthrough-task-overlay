package com.prifguide.route;

import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApproachTest {
    private static WorldPoint at(int x, int y) {
        return new WorldPoint(x, y, 0);
    }

    // Sample the walking path as it reaches each two-tile threshold, without standing on the pin.
    @Test
    void fromWebToGate() {
        assertEquals(at(3123, 3954), Approach.via(at(3158, 3952), false).waypoint.tile);
        assertEquals(at(3103, 3960), Approach.via(at(3125, 3954), false).waypoint.tile);
        assertEquals(at(3083, 3960), Approach.via(at(3105, 3960), false).waypoint.tile);
        assertEquals(at(3053, 3930), Approach.via(at(3085, 3960), false).waypoint.tile);
        assertEquals(at(3023, 3928), Approach.via(at(3055, 3932), false).waypoint.tile);
        assertEquals(at(3003, 3911), Approach.via(at(3025, 3930), false).waypoint.tile);
        assertNull(Approach.via(at(3005, 3911), false));
        assertNull(Approach.via(at(2998, 3916), false));
    }

    @Test
    void fromGateToWeb() {
        assertEquals(at(3003, 3911), Approach.via(at(2998, 3916), true).waypoint.tile);
        assertEquals(at(3023, 3928), Approach.via(at(3001, 3912), true).waypoint.tile);
        assertEquals(at(3053, 3930), Approach.via(at(3021, 3926), true).waypoint.tile);
        assertEquals(at(3083, 3960), Approach.via(at(3051, 3929), true).waypoint.tile);
        assertEquals(at(3103, 3960), Approach.via(at(3081, 3958), true).waypoint.tile);
        assertEquals(at(3123, 3954), Approach.via(at(3101, 3959), true).waypoint.tile);
        assertNull(Approach.via(at(3121, 3955), true));
        assertNull(Approach.via(at(3158, 3952), true));
    }

    @Test
    void intermediateMarkersOnlyPointForward() {
        for (int x = 2998; x <= 3158; x++) {
            Step west = Approach.via(at(x, 3911), false);
            if (west != null) {
                assertTrue(west.waypoint.tile.getX() < x - 2);
                assertEquals("travel", west.id);
                assertEquals(Section.WILD, west.group);
                assertEquals(Skill.AGILITY, west.goal.skill);
                assertEquals(52, west.goal.level);
            }
            Step east = Approach.via(at(x, 3911), true);
            if (east != null) {
                assertTrue(east.waypoint.tile.getX() > x + 2);
                assertEquals("return", east.id);
                assertEquals(Section.WILD, east.group);
                assertNull(east.goal);
            }
        }
    }

    @Test
    void noIntermediateMarkersElsewhere() {
        assertNull(Approach.via(at(3090, 3475), false));
        assertNull(Approach.via(at(2998, 3931), true));
        assertNull(Approach.via(at(3005, 10362), true));
        assertNull(Approach.via(at(3210, 3950), false));
        assertNull(Approach.via(new WorldPoint(3090, 3960, 1), false));
    }
}
