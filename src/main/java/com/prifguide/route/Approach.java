package com.prifguide.route;

import com.prifguide.data.CourseSites;
import com.prifguide.data.Waypoint;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;

/** The open route between the course gate and the Deserted Keep web goes north of Mage Arena. */
final class Approach {
    // Ordered west to east. A player running two tiles per tick can pass a marker without landing on it.
    private static final Approach[] CROSSINGS = {
        new Approach(CourseSites.SOUTH_FENCE,
            "Round the south side of the course fence to reach the entrance.",
            "Follow the course fence southeast after crossing the walkway."),
        new Approach(CourseSites.EAST_OF_COURSE,
            "Head west toward the course, then follow its eastern fence south.",
            "Run northeast away from the fence toward the west side of the lava."),
        new Approach(CourseSites.WEST_OF_LAVA,
            "Go southwest around the lava. Stay north of the Wilderness boundary gates.",
            "Head east to the lava, then follow its west side north."),
        new Approach(CourseSites.WEST_OF_ARENA,
            "Pass the northwest corner of Mage Arena before turning southwest.",
            "Run northeast around the lava to the north side of Mage Arena."),
        new Approach(CourseSites.NORTH_OF_ARENA,
            "Stay on the open strip north of Mage Arena and keep heading west.",
            "Stay on the open strip north of Mage Arena and keep heading east."),
        new Approach(CourseSites.EAST_OF_ARENA,
            "Head west from the web. Keep north of Mage Arena on the way to the course.",
            "Pass the northeast corner of Mage Arena. Continue east to the Deserted Keep web.")
    };

    private final int x;
    private final Step outbound;
    private final Step inbound;

    private Approach(Waypoint marker, String west, String east) {
        x = marker.tile.getX();
        outbound = Step.train("travel", Section.WILD, "West to the course", west, marker, Skill.AGILITY, 52);
        inbound = Step.visit("return", Section.WILD, "East to the Keep", east, marker);
    }

    static Step via(WorldPoint player, boolean returning) {
        if (player == null || player.getPlane() != 0 || Course.inside(player)) return null;
        int x = player.getX(), y = player.getY();
        if (x < 2940 || x > 3170 || y < 3890 || y > 3967) return null;
        for (int i = 0; i < CROSSINGS.length; i++) {
            if (returning) {
                Approach east = CROSSINGS[i];
                if (east.x > x + 2) return east.inbound;
            } else {
                Approach west = CROSSINGS[CROSSINGS.length - 1 - i];
                if (west.x < x - 2) return west.outbound;
            }
        }
        return null; // Route supplies the gate or web on the final leg.
    }
}
