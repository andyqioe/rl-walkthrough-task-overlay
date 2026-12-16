package com.prifguide.data;

import net.runelite.api.gameval.ObjectID;

/** Walkable approach tiles and the nearby objects to highlight. See docs/course.md. */
public final class CourseSites {
    private CourseSites() {}

    public static final Waypoint SOUTH_FENCE = Waypoint.at("South fence", 3003, 3911, 0);
    public static final Waypoint EAST_OF_COURSE = Waypoint.at("East of course", 3023, 3928, 0);
    public static final Waypoint WEST_OF_LAVA = Waypoint.at("West of lava", 3053, 3930, 0);
    public static final Waypoint WEST_OF_ARENA = Waypoint.at("West of arena", 3083, 3960, 0);
    public static final Waypoint NORTH_OF_ARENA = Waypoint.at("North of arena", 3103, 3960, 0);
    public static final Waypoint EAST_OF_ARENA = Waypoint.at("East of arena", 3123, 3954, 0);

    public static final Waypoint DISPENSER = Waypoint.object("Dispenser", 3005, 3935, 0, 53224);
    // The two ends of the pipe have the same object ID. Only the south end starts a lap.
    public static final Waypoint PIPE = Waypoint.object("Pipe", 3004, 3937, 0, ObjectID.OBSTICAL_PIPE2);
    public static final Waypoint ROPE = Waypoint.object("Ropeswing", 3005, 3952, 0, ObjectID.OBSTICAL_ROPESWING2);
    public static final Waypoint STONES = Waypoint.object("Stones", 3002, 3960, 0, ObjectID.STEPPINGSTONE1);
    public static final Waypoint LOG = Waypoint.object("Log", 3002, 3945, 0, ObjectID.WILDERNESS_LOG_BALANCE1);
    public static final Waypoint ROCKS = Waypoint.object("Rocks", 2994, 3937, 0, ObjectID.WILDCLIMBINGROCK);
    public static final Waypoint LADDER = Waypoint.object("Climb up", 3005, 10362, 0, ObjectID.LADDER_FROM_CELLAR);
    public static final Waypoint EXIT = Waypoint.object("Exit gate", 2998, 3931, 0,
        ObjectID.BALANCEGATE52B_LEFT, ObjectID.BALANCEGATE52B_RIGHT);
}
