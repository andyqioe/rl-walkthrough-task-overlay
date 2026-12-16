package com.prifguide.data;

import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;

/** Agility Pyramid approach, landings and fallback rooftops. See docs/pyramid.md. */
public final class PyramidSites {
    private PyramidSites() {}

    public static boolean inCamp(WorldPoint p) {
        return p.getPlane() == 0 && p.getX() >= 3337 && p.getX() <= 3350 && p.getY() >= 2822 && p.getY() <= 2831;
    }

    public static boolean inBasin(WorldPoint p) {
        int x = p.getX(), y = p.getY();
        return p.getPlane() == 0 && (
            (x >= 3351 && x <= 3378 && y >= 2824 && y <= 2858)
            || (x >= 3348 && x <= 3350 && y >= 2833 && y <= 2852)
            || (x >= 3379 && x <= 3380 && y >= 2831 && y <= 2851));
    }

    public static final Waypoint SHANTAY_PASS = Waypoint.object("Shantay Pass", 3302, 3116, 0,
        ObjectID.SHANTAY_PASS_HENGE_DOORWAY);
    public static final Waypoint SHANTAY_MERCHANT = Waypoint.npc("Rug Merchant", 3311, 3109, 0,
        NpcID.MAGIC_CARPET_SELLER1);
    public static final Waypoint POLLNIVNEACH_MERCHANT = Waypoint.npc("South Rug Merchant", 3348, 2942, 0,
        NpcID.MAGIC_CARPET_SELLER3);
    public static final Waypoint OUTER_ENTRY = Waypoint.object("Outer rocks", 3335, 2828, 0,
        ObjectID.NTK_AGILITY_CLIMBING_ROCKS_1);
    public static final Waypoint SIMON = Waypoint.npc("Simon Templeton", 3344, 2828, 0,
        NpcID.AGILITY_PYRAMID_SIMON);
    public static final Waypoint INNER_ENTRY = Waypoint.object("Inner rocks", 3349, 2828, 0,
        ObjectID.NTK_AGILITY_CLIMBING_ROCKS_2);
    public static final Waypoint BASE_STAIRS = Waypoint.object("Pyramid stairs", 3354, 2831, 0,
        ObjectID.AGILITY_PYRAMID_STEPS1);
    public static final Waypoint INNER_EXIT = Waypoint.object("Inner rocks", 3351, 2828, 0,
        ObjectID.NTK_AGILITY_CLIMBING_ROCKS_2);
    public static final Waypoint OUTER_EXIT = Waypoint.object("Outer rocks", 3337, 2828, 0,
        ObjectID.NTK_AGILITY_CLIMBING_ROCKS_1);

    // Floor 1, region 13356, plane 1.
    public static final Waypoint F1_WEST_ROLL = Waypoint.at("Stone block", 3354, 2843, 1);
    public static final Waypoint F1_WEST_WALL = Waypoint.object("Low wall", 3354, 2849, 1,
        ObjectID.AGILITY_PYRAMID_LOW_WALL);
    public static final Waypoint F1_NORTH_LEDGE = Waypoint.object("Ledge", 3364, 2851, 1,
        ObjectID.AGILITY_PYRAMID_LEDGE_HOTSPOT);
    public static final Waypoint F1_EAST_PLANK = Waypoint.object("Plank", 3375, 2845, 1,
        ObjectID.AGILITY_PYRAMID_PLANK_START);
    public static final Waypoint F1_EAST_ROLL = Waypoint.at("Stone block", 3374, 2834, 1);
    public static final Waypoint F1_SOUTH_GAP = Waypoint.object("Cross gap", 3370, 2831, 1,
        ObjectID.AGILITY_PYRAMID_WALLHANG_START_SOUTH_HOTSPOT);
    public static final Waypoint F1_SOUTH_LEDGE = Waypoint.object("Ledge", 3362, 2831, 1,
        ObjectID.AGILITY_PYRAMID_LEDGEBALANCE_START_SOUTH_HOTSPOT);
    public static final Waypoint F1_STAIRS = Waypoint.object("Stairs", 3356, 2833, 1,
        ObjectID.AGILITY_PYRAMID_STEPS1);

    // Floor 2, region 13356, plane 2.
    public static final Waypoint F2_WEST_GAP = Waypoint.object("Cross gap", 3356, 2837, 2,
        ObjectID.AGILITY_PYRAMID_WALLHANG_START_WEST_HOTSPOT);
    public static final Waypoint F2_WEST_JUMP = Waypoint.object("Jump gap", 3356, 2847, 2,
        ObjectID.AGILITY_PYRAMID_JUMP_HOTSPOT);
    public static final Waypoint F2_NORTH_GAP = Waypoint.object("Cross gap", 3360, 2849, 2,
        ObjectID.AGILITY_PYRAMID_WALLHANG_START_HOTSPOT_GROUND);
    public static final Waypoint F2_NORTH_ROLL = Waypoint.at("Stone block", 3370, 2849, 2);
    public static final Waypoint F2_SLIDER = Waypoint.at("Sliding block", 3372, 2846, 2);
    public static final Waypoint F2_EAST_LEDGE = Waypoint.object("Ledge", 3372, 2839, 2,
        ObjectID.AGILITY_PYRAMID_LEDGE_HOTSPOT);
    public static final Waypoint F2_SOUTH_WALL = Waypoint.object("Low wall", 3370, 2833, 2,
        ObjectID.AGILITY_PYRAMID_LOW_WALL);
    public static final Waypoint F2_SOUTH_JUMP = Waypoint.object("Jump gap", 3364, 2833, 2,
        ObjectID.AGILITY_PYRAMID_JUMP_HOTSPOT);
    public static final Waypoint F2_STAIRS = Waypoint.object("Stairs", 3358, 2835, 2,
        ObjectID.AGILITY_PYRAMID_STEPS1);

    // Floor 3, region 13356, plane 3.
    public static final Waypoint F3_WEST_WALL = Waypoint.object("Low wall", 3358, 2839, 3,
        ObjectID.AGILITY_PYRAMID_LOW_WALL);
    public static final Waypoint F3_WEST_LEDGE = Waypoint.object("Ledge", 3358, 2843, 3,
        ObjectID.AGILITY_PYRAMID_LEDGEBALANCE_START_WEST_HOTSPOT);
    public static final Waypoint F3_EAST_JUMP = Waypoint.object("Jump gap", 3370, 2841, 3,
        ObjectID.AGILITY_PYRAMID_JUMP_HOTSPOT);
    public static final Waypoint F3_SOUTH_PLANK = Waypoint.object("Plank", 3370, 2835, 3,
        ObjectID.AGILITY_PYRAMID_PLANK_START);
    public static final Waypoint F3_STAIRS = Waypoint.object("Stairs", 3360, 2837, 3,
        ObjectID.AGILITY_PYRAMID_STEPS1);

    // Floor 4, region 12105, plane 2.
    public static final Waypoint F4_WEST_JUMP = Waypoint.object("Jump gap", 3040, 4697, 2,
        ObjectID.AGILITY_PYRAMID_JUMP_HOTSPOT);
    public static final Waypoint F4_NORTH_WALL = Waypoint.object("Low wall", 3042, 4701, 2,
        ObjectID.AGILITY_PYRAMID_LOW_WALL);
    public static final Waypoint F4_SLIDER = Waypoint.at("Sliding block", 3048, 4701, 2);
    public static final Waypoint F4_EAST_ROLL = Waypoint.at("Stone block", 3048, 4698, 2);
    public static final Waypoint F4_EAST_JUMP = Waypoint.object("Jump gap", 3048, 4695, 2,
        ObjectID.AGILITY_PYRAMID_JUMP_HOTSPOT);
    public static final Waypoint F4_SOUTH_WALL = Waypoint.object("Low wall", 3047, 4693, 2,
        ObjectID.AGILITY_PYRAMID_LOW_WALL);
    public static final Waypoint F4_STAIRS = Waypoint.object("Stairs", 3042, 4695, 2,
        ObjectID.AGILITY_PYRAMID_STEPS1);

    // Floor 5, region 12105, plane 3.
    public static final Waypoint F5_ROCKS = Waypoint.object("Climbing rocks", 3043, 4697, 3,
        ObjectID.AGILITY_PYRAMID_WALL_ROCKS);
    public static final Waypoint F5_NORTH_ROLL = Waypoint.at("Stone block", 3045, 4700, 3);
    public static final Waypoint F5_EAST_JUMP = Waypoint.object("Jump gap", 3046, 4697, 3,
        ObjectID.AGILITY_PYRAMID_JUMP_HOTSPOT);
    public static final Waypoint F5_DOORWAY = Waypoint.object("Doorway", 3045, 4696, 3,
        ObjectID.AGILITY_PYRAMID_DOOR_HOTSPOT,
        ObjectID.AGILITY_PYRAMID_DOOR_HOTSPOT_MIRROR);

    // Draynor Village prerequisite below 30 Agility.
    public static final Waypoint DRAYNOR_START = Waypoint.object("Rough wall", 3103, 3279, 0,
        ObjectID.ROOFTOPS_DRAYNOR_WALLCLIMB);
    public static final Waypoint DRAYNOR_FIRST_ROPE = Waypoint.object("Draynor rooftop", 3098, 3277, 3,
        ObjectID.ROOFTOPS_DRAYNOR_TIGHTROPE_1);
    public static final Waypoint DRAYNOR_SECOND_ROPE = Waypoint.object("Draynor rooftop", 3092, 3276, 3,
        ObjectID.ROOFTOPS_DRAYNOR_TIGHTROPE_2);
    public static final Waypoint DRAYNOR_NARROW_WALL = Waypoint.object("Draynor rooftop", 3089, 3264, 3,
        ObjectID.ROOFTOPS_DRAYNOR_WALLCROSSING);
    public static final Waypoint DRAYNOR_WALL = Waypoint.object("Draynor rooftop", 3088, 3256, 3,
        ObjectID.ROOFTOPS_DRAYNOR_WALLSCRAMBLE);
    public static final Waypoint DRAYNOR_GAP = Waypoint.object("Draynor rooftop", 3095, 3255, 3,
        ObjectID.ROOFTOPS_DRAYNOR_LEAPDOWN);
    public static final Waypoint DRAYNOR_CRATE = Waypoint.object("Draynor rooftop", 3102, 3261, 3,
        ObjectID.ROOFTOPS_DRAYNOR_CRATE);
}
