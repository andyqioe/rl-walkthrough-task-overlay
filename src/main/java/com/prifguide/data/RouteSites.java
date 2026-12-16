package com.prifguide.data;

import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/** Destinations between activities. Object pins use the approach side of a crossing. */
public final class RouteSites {
    private RouteSites() {}

    public static final int BRIMHAVEN_ARENA = 11157;
    public static final Waypoint IZZY = Waypoint.npc("Cap’n Izzy", 2809, 3193, 0, NpcID.AGILITYARENA_CLERK);
    public static final Waypoint ALFONSE = Waypoint.npc("Alfonse", 2793, 3188, 0, NpcID.ALFONSE_THE_WAITER);
    public static final Waypoint BANK = Waypoint.object("Edgeville bank", 3094, 3491, 0, ObjectID.BANKBOOTH);
    public static final Waypoint LEVER = Waypoint.object("Edgeville lever", 3090, 3475, 0, ObjectID.EDGEVILLE_WILDY_LEVER);
    public static final Waypoint WEB_SOUTH = Waypoint.object("Deserted Keep web", 3158, 3950, 0, ObjectID.BIGWEB_SLASHABLE);
    public static final Waypoint WEB_NORTH = Waypoint.object("Deserted Keep web", 3158, 3952, 0, ObjectID.BIGWEB_SLASHABLE);
    public static final Waypoint ENTRANCE = Waypoint.object("Course entrance", 2998, 3916, 0, ObjectID.BALANCEGATE52A);
    public static final Waypoint RETURN_LEVER = Waypoint.object("Return lever", 3153, 3923, 0,
        ObjectID.WILDOUTLEVER, ObjectID.WILDOUTLEVER_DEFAULT, ObjectID.WILDOUTLEVER_DIARY, ObjectID.WILDOUTLEVER_DIARY_SWAPPED);
    public static final Waypoint DITCH_SOUTH = Waypoint.object("Edgeville ditch", 3090, 3520, 0, ObjectID.DITCH_WILDERNESS_COVER);
    public static final Waypoint DITCH_NORTH = Waypoint.object("Edgeville ditch", 3090, 3523, 0, ObjectID.DITCH_WILDERNESS_COVER);
    public static final Waypoint BEYOND_DITCH = Waypoint.at("Beyond ditch", 3090, 3528, 0);
    public static final Waypoint PUB = Waypoint.object("Pub trapdoor", 2906, 3537, 0, ObjectID.ROGUESDEN_TRAPDOOR_ENTRANCE);
    public static final Waypoint MARTIN = Waypoint.npc("Martin Thwait", 3051, 4974, 1, NpcID.ROGUESDEN_TRADER);
    public static final Waypoint PASSAGE = Waypoint.object("Passageway", 3061, 4985, 1, ObjectID.ROGUESDEN_PASSAGE_TO_PUB);
    public static final Waypoint COFFER = Waypoint.object("LMS coffer", 3139, 3634, 0, ObjectID.BR_COFFER);
}
