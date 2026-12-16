package com.prifguide.route;

import com.prifguide.data.Waypoint;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;

import static com.prifguide.data.PyramidSites.*;
import static com.prifguide.route.Section.PREP;

/** Re-evaluate the current landing after every fall. See docs/pyramid.md for map sources. */
final class Pyramid {
    private Pyramid() {}

    static Step guide(WorldPoint player, int tops, int coins, int agilityLevel) {
        int x = player == null ? 0 : player.getX();
        int y = player == null ? 0 : player.getY();
        int plane = player == null ? 0 : player.getPlane();

        // The final two circuits are a separate copy of the pyramid, with different planes.
        if (x >= 3040 && x <= 3049 && y >= 4693 && y <= 4702) {
            if (plane == 2) return fourth(x, y);
            if (plane == 3) return summit(x, y, tops);
        }
        if (x >= 3354 && x <= 3375 && y >= 2831 && y <= 2852) {
            if (plane == 1) return first(x, y);
            if (plane == 2) return second(x, y);
            if (plane == 3) return third(x, y);
        }

        if (agilityLevel < 30) return draynor(x, y, plane);

        boolean camp = plane == 0 && x >= 3337 && x <= 3350 && y >= 2822 && y <= 2831;
        boolean basin = plane == 0 && (
            (x >= 3351 && x <= 3378 && y >= 2824 && y <= 2858)
            || (x >= 3348 && x <= 3350 && y >= 2833 && y <= 2852)
            || (x >= 3379 && x <= 3380 && y >= 2831 && y <= 2851));
        boolean ready = coins >= 160_000 && agilityLevel >= 52;
        if (basin && (tops > 0 || ready)) {
            return route("Return to camp", "Climb the rocks west of the stairs to reach Simon's camp.",
                INNER_EXIT);
        }
        if (camp && tops > 0) {
            return route("Sell the pyramid top", "Use each top on Simon Templeton for 10,000 gp. Check your coins and Agility separately before leaving.",
                SIMON);
        }
        if (ready && tops == 0) {
            if (camp) {
                return route("Leave the pyramid", "Climb west out of camp. Keep 150,000 gp available for the Wilderness dispenser.",
                    OUTER_EXIT);
            }
            return Step.train("pyramid", PREP, "Pyramid goals met",
                "You have 52+ Agility and at least 160,000 gp. Move on to trip preparation.", Skill.AGILITY, 52);
        }
        if (basin) {
            int needed = (160_000 - coins + 9_999) / 10_000;
            String goal = coins >= 160_000 ? "Keep training to 52 Agility."
                : "Sell " + needed + (needed == 1 ? " more top" : " more tops") + " to reach 160k.";
            return route("Climb the pyramid", "Use the southwest stairs. Go clockwise, starting north. Reserve one slot for the top. " + goal,
                BASE_STAIRS);
        }
        if (camp) {
            return route("Enter the basin", "Talk to Simon on your first visit. Climb the eastern rocks toward the pyramid. Obstacle falls can deal 10 damage.",
                INNER_ENTRY);
        }
        if (y >= 3116 && y < 4000) {
            return route("Enter the desert", "Go south through Shantay Pass. Bring filled waterskins, food, a pass (5 gp unless exempt) and up to 400 gp for two carpet rides.",
                SHANTAY_PASS);
        }
        if (x >= 3280 && x <= 3330 && y >= 3085 && y < 3116) {
            return route("Fly to Pollnivneach", "Travel with the Rug Merchant to Pollnivneach. You can also walk southeast to save the fare.",
                SHANTAY_MERCHANT);
        }
        if (x >= 3320 && x <= 3370 && y >= 2938 && y <= 3020) {
            return route("Cross Pollnivneach", "Walk through town to the southern Rug Merchant and travel to Nardah. To save the fare, walk south to the pyramid.",
                POLLNIVNEACH_MERCHANT);
        }
        return route("Reach the pyramid", "Bring filled waterskins and food. The pyramid lies southwest of Nardah. Cross the rocks on the west side into Simon's camp.",
            OUTER_ENTRY);
    }

    // Each floor runs clockwise from its southwest stairs. Stone rolls are triggered by
    // walking across a seam, so their markers are landing tiles, not clickable objects.
    private static Step first(int x, int y) {
        if (x <= 3355 && y <= 2841) return obstacle(1, F1_WEST_ROLL, "Walk north over the rolling stone. Keep moving clockwise.");
        if (x <= 3355 && y <= 2849) return obstacle(1, F1_WEST_WALL, "Climb over the wall on the west side.");
        if (y >= 2850 && x <= 3367) return obstacle(1, F1_NORTH_LEDGE, "Go east and cross the north ledge.");
        if (y >= 2841) return obstacle(1, F1_EAST_PLANK, "Round the northeast corner. Cross the plank heading south.");
        if (y >= 2836) return obstacle(1, F1_EAST_ROLL, "Walk south over the second rolling stone.");
        if (x >= 3372) return obstacle(1, F1_SOUTH_GAP, "Turn west and cross the gap on the south side.");
        if (x >= 3364) return obstacle(1, F1_SOUTH_LEDGE, "Continue west across the ledge.");
        return stairs(1, F1_STAIRS);
    }

    private static Step second(int x, int y) {
        if (x <= 3357 && y <= 2840) return obstacle(2, F2_WEST_GAP, "Cross the first gap on the west side heading north.");
        if (x <= 3357 && y <= 2848) return jump(2, F2_WEST_JUMP);
        if (y >= 2849 && x <= 3359) return obstacle(2, F2_NORTH_GAP, "Turn east and cross the gap.");
        if (y >= 2849 && x <= 3368) return obstacle(2, F2_NORTH_ROLL, "Walk east over the rolling stone. Watch for the sliding block around the corner.");
        if (y >= 2847) return obstacle(2, F2_SLIDER, "Turn south. Wait for the block to retract before passing it.");
        if (y >= 2837) return obstacle(2, F2_EAST_LEDGE, "Continue south across the ledge.");
        if (x >= 3371) return obstacle(2, F2_SOUTH_WALL, "Turn west and climb over the wall.");
        if (x >= 3366) return jump(2, F2_SOUTH_JUMP);
        return stairs(2, F2_STAIRS);
    }

    private static Step third(int x, int y) {
        if (x <= 3359 && y <= 2839) return obstacle(3, F3_WEST_WALL, "Climb over the wall to the north.");
        if (x <= 3359 && y <= 2846) return obstacle(3, F3_WEST_LEDGE, "Cross the ledge going north.");
        if (y >= 2841) return jump(3, F3_EAST_JUMP);
        if (x >= 3366) return obstacle(3, F3_SOUTH_PLANK, "Turn west at the southeast corner. Cross the plank.");
        return stairs(3, F3_STAIRS);
    }

    private static Step fourth(int x, int y) {
        if (x <= 3041 && y <= 4698) return jump(4, F4_WEST_JUMP);
        if (x <= 3042 && y >= 4699) return obstacle(4, F4_NORTH_WALL, "Climb over the north wall heading east.");
        if (x <= 3047 && y >= 4701) return obstacle(4, F4_SLIDER, "Continue east. Wait for the block to retract before passing it.");
        if (y >= 4700) return obstacle(4, F4_EAST_ROLL, "Turn south and walk over the rolling stone.");
        if (y >= 4695) return jump(4, F4_EAST_JUMP);
        if (x >= 3048) return obstacle(4, F4_SOUTH_WALL, "Head west over the last wall.");
        return stairs(4, F4_STAIRS);
    }

    private static Step summit(int x, int y, int tops) {
        if (tops == 0 && (x <= 3043 || x == 3044 && y >= 4697)) {
            return obstacle(5, F5_ROCKS, "Leave a slot free and climb the rocks for the gold pyramid top. Check your inventory before continuing.");
        }
        if (x <= 3044 && y >= 4697) return obstacle(5, F5_NORTH_ROLL, "Walk north, then east over the last rolling stone.");
        if (y >= 4697) return jump(5, F5_EAST_JUMP);
        String instruction = tops > 0
            ? "Enter the doorway to return to the base and reset the top for the next lap."
            : "No pyramid top in your inventory. The doorway ends this lap without a sale. Collect the top at the west rocks next time.";
        return obstacle(5, F5_DOORWAY, instruction);
    }

    private static Step jump(int floor, Waypoint waypoint) {
        return obstacle(floor, waypoint, "Follow the edge clockwise and jump the marked gap.");
    }

    private static Step stairs(int floor, Waypoint waypoint) {
        return obstacle(floor, waypoint, "Climb the stairs in the southwest corner to the next level.");
    }

    private static Step obstacle(int floor, Waypoint waypoint, String instruction) {
        return route("Pyramid " + floor + "/5 · " + waypoint.label, instruction, waypoint);
    }

    private static Step route(String title, String instruction, Waypoint waypoint) {
        return Step.train("pyramid", PREP, title, instruction, waypoint, Skill.AGILITY, 52);
    }

    private static Step draynor(int x, int y, int plane) {
        if (plane == 3 && x >= 3087 && x <= 3103 && y >= 3255 && y <= 3281) {
            if (y >= 3277 && x >= 3098) return roof(DRAYNOR_FIRST_ROPE, "Cross the first tightrope west.");
            if (y >= 3273) return roof(DRAYNOR_SECOND_ROPE, "Cross the second tightrope south.");
            if (y >= 3264) return roof(DRAYNOR_NARROW_WALL, "Balance along the narrow wall.");
            if (x <= 3088 && y >= 3256) return roof(DRAYNOR_WALL, "Climb the wall at the south end.");
            if (x <= 3095) return roof(DRAYNOR_GAP, "Jump the gap to the east.");
            return roof(DRAYNOR_CRATE, "Climb down the crate and repeat.");
        }
        return roof(DRAYNOR_START,
            "The pyramid needs 30 Agility. Start Draynor Village laps at the rough wall by the wheat field north of the bank.");
    }

    private static Step roof(Waypoint waypoint, String instruction) {
        return Step.train("pyramid", PREP, "Train to 30 Agility", instruction, waypoint, Skill.AGILITY, 30);
    }
}
