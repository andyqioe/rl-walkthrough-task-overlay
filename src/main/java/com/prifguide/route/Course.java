package com.prifguide.route;

import com.prifguide.data.CourseSites;
import com.prifguide.data.Waypoint;
import java.util.Locale;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;

/** One player's lap. Positions alone cannot distinguish a successful swing from a ladder climb. */
final class Course {
    private static final Step PIPE = lap("1/5 · Squeeze through",
        "Use the south end of the pipe beside the dispenser. Pass all five obstacles in order for the lap bonus.",
        CourseSites.PIPE);
    private static final Step ROPE = lap("2/5 · Swing north",
        "Use the ropeswing from the south side of the pit. After a fall, run back to this side and retry.",
        CourseSites.ROPE);
    private static final Step STONES = lap("3/5 · Cross the stones",
        "Cross west from the first stepping stone. A slip costs Hitpoints. Return to the east edge and retry.",
        CourseSites.STONES);
    private static final Step LOG = lap("4/5 · Balance west",
        "Walk across the log from its east end. If you fall, climb out and retry the log. You already crossed the stones.",
        CourseSites.LOG);
    private static final Step ROCKS = lap("5/5 · Climb the rocks",
        "Climb any of the three rocks on the south lip. Tag the dispenser after the lap before using the pipe again.",
        CourseSites.ROCKS);
    private static final Step TAG = dispenser("Tag the dispenser",
        "Keep the looting bag open. Tag for loot and a ticket before the next pipe or your streak resets. Leave a slot for supplies.");
    private static final Step LADDER = lap("Climb out of the pit",
        "Use the northeast ladder. Watch for skeletons and other players. Retry the obstacle you fell from to keep the lap bonus.",
        CourseSites.LADDER);
    static final Step EXIT = lap("Leave the course",
        "Open the south gate and cross the walkway. Leaving forfeits your deposit and resets the reward streak.",
        CourseSites.EXIT);

    private WorldPoint location;
    private Step expected;
    private int lastXp = -1;
    private int lastTickets;
    private boolean wasAvailable;

    private static Step lap(String title, String instruction, Waypoint site) {
        return Step.train("laps", Section.WILD, title, instruction, site, Skill.AGILITY, 70);
    }

    static Step dispenser(String title, String instruction) {
        return lap(title, instruction, CourseSites.DISPENSER);
    }

    // Redeeming tickets shares the dispenser with tagging, but needs neither payment nor a bag.
    static boolean needsLootSetup(Step step) {
        return step == PIPE || step == TAG;
    }

    static Step exitFrom(Step step) {
        return step == LADDER || step == ROCKS ? step : EXIT;
    }

    // Follow the fence, excluding the exterior walkway, Ice Plateau and adjacent Wilderness.
    // The east and west limits change at the diagonal sections of railing. See docs/course.md.
    static boolean inside(WorldPoint player) {
        if (player == null || player.getPlane() != 0) return false;
        int x = player.getX(), y = player.getY();
        if (y >= 10340 && y <= 10364) return x >= 2992 && x <= 3006;
        if (y < 3931 || y > 3966) return false;
        if (y <= 3932) return x >= 2992 && x <= 3004;
        if (y <= 3934) return x >= 2991 && x <= 3006;
        if (y <= 3945) return x >= 2988 && x <= 3006;
        if (y <= 3947) return x >= 2992 && x <= 3007;
        if (y <= 3950) return x >= 2993 && x <= 3008;
        if (y == 3951) return x >= 2992 && x <= 3008;
        if (y <= 3959) return x >= 2990 && x <= 3009;
        return x >= 2990 && x <= 3007;
    }

    boolean active() { return location != null; }

    void reset() {
        location = null;
        expected = null;
        lastXp = -1;
        lastTickets = 0;
        wasAvailable = false;
    }

    // Count a ticket only between consecutive in-course samples, never across a login or hop.
    boolean observe(WorldPoint player, boolean available, int tickets, int agilityXp) {
        if (!inside(player)) {
            reset();
            return false;
        }
        boolean newTicket = active() && tickets == lastTickets + 1;
        location = player;
        int gain = lastXp < 0 ? 0 : agilityXp - lastXp;
        boolean claimed = (wasAvailable && !available) || tickets > lastTickets;
        lastXp = agilityXp;
        lastTickets = tickets;
        wasAvailable = available;
        advance(player.getX(), player.getY(), gain, claimed, available);
        return newTicket;
    }

    private void advance(int x, int y, int gain, boolean claimed, boolean available) {
        if (y >= 10340) {
            // Both pits lead to the same ladder. Keep the failed obstacle while walking there.
            if (expected != ROPE && expected != LOG) expected = y >= 10354 ? ROPE : LOG;
            return;
        }
        if (expected == null || expected == TAG && claimed) expected = infer(x, y);

        // Agility XP is exposed in whole numbers. A failed crossing does not advance the lap.
        if (gain == 12 || gain == 13) expected = ROPE;
        if (gain == 20) {
            if (expected == ROPE && x >= 3003 && y >= 3952) expected = STONES;
            else if (expected == STONES && y >= 3958) expected = LOG;
            else if (expected == LOG && y <= 3948) expected = ROCKS;
        }
        if (available || gain == 498 || gain == 499) expected = TAG;

        // The southwest platform is disconnected from the exit except via the climbing rocks.
        if (rocksSide(x, y)) {
            expected = ROCKS;
            return;
        }
        if (expected == ROCKS && y <= 3933) expected = PIPE; // No bonus after a skipped obstacle.
    }

    // Changing the lap target can change the instruction without consuming a second game sample.
    Step direction(boolean leaving) {
        if (!active()) return null;
        if (location.getY() >= 10340) return LADDER;
        if (!leaving || expected == ROCKS) return expected;
        if (location.distanceTo(CourseSites.EXIT.tile) <= 2) return EXIT;
        if (expected == TAG) return TAG;
        return lastTickets > 0 ? redeem(lastTickets) : EXIT;
    }

    private static boolean rocksSide(int x, int y) {
        if (y < 3936 || y > 3948) return false;
        if (y <= 3938) return x <= 2998;
        return y <= 3942 ? x <= 3001 : x <= 2995;
    }

    // Used when enabling the plugin partway through a lap, before the first observed XP gain.
    private static Step infer(int x, int y) {
        if (rocksSide(x, y)) return ROCKS;
        if (y >= 3958 && x >= 2997) return STONES;
        if (y >= 3943 && x <= 3002) return LOG;
        if (y >= 3948) return ROPE;
        return PIPE;
    }

    private static Step redeem(int tickets) {
        int rate = tickets >= 101 ? 230 : tickets >= 51 ? 220 : tickets >= 11 ? 210 : 200;
        return dispenser("Redeem before leaving", String.format(Locale.ENGLISH,
            "If safe, choose Redeem for %,d XP (%,d tickets at %d each). If threatened, head directly to the south gate.",
            (long) tickets * rate, tickets, rate));
    }
}
