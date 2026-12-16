package com.prifguide.route;

import com.prifguide.data.CourseSites;
import java.util.List;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CourseTest {
    private final Course course = new Course();

    private static WorldPoint at(int x, int y) {
        return new WorldPoint(x, y, 0);
    }

    private Step next(WorldPoint point, boolean available, boolean leaving, int tickets, int xp) {
        course.observe(point, available, tickets, xp);
        return course.direction(leaving);
    }

    private Step guide(WorldPoint point, boolean available, boolean leaving, int tickets) {
        course.reset();
        return next(point, available, leaving, tickets, 0);
    }

    private Step tick(int x, int y, int xp) {
        return next(at(x, y), false, false, 0, xp);
    }

    // The expected anchors are independent of the production gameval names.
    @ParameterizedTest
    @CsvSource({
        "2998,3931, 3004,3937, 23137",
        "3004,3950, 3005,3952, 23132",
        "3005,3958, 3002,3960, 23556",
        "2996,3960, 3002,3945, 23542",
        "2994,3945, 2994,3937, 23640",
        "3005,10355, 3005,10362, 17385",
        "2999,10345, 3005,10362, 17385"
    })
    void recoversMidLap(int x, int y, int targetX, int targetY, int object) {
        Step s = guide(at(x, y), false, false, 0);
        assertEquals(at(targetX, targetY), s.waypoint.tile);
        assertEquals(List.of(object), s.waypoint.objects);
        assertTrue(s.instruction.length() <= 170);
        assertEquals(Skill.AGILITY, s.goal.skill);
        assertEquals(70, s.goal.level);
    }

    @ParameterizedTest
    @CsvSource({"12,498", "12,499", "13,498", "13,499"})
    void wholeNumberXpAndClaim(int pipeXp, int rockXp) {
        int xp = 130000;
        assertSame(CourseSites.PIPE, tick(3004, 3937, xp).waypoint);
        xp += pipeXp;
        assertSame(CourseSites.ROPE, tick(3004, 3950, xp).waypoint);
        assertSame(CourseSites.STONES, tick(3005, 3958, xp + 20).waypoint);
        assertSame(CourseSites.LOG, tick(2996, 3960, xp + 40).waypoint);
        assertSame(CourseSites.ROCKS, tick(2994, 3945, xp + 60).waypoint);
        xp += 60 + rockXp;
        Step tag = tick(2994, 3933, xp);
        assertEquals(at(3005, 3935), tag.waypoint.tile);
        assertEquals(List.of(53224), tag.waypoint.objects);
        assertSame(CourseSites.PIPE, next(at(3005, 3935), false, false, 1, xp).waypoint);
        // A ticket redemption must never look like an obstacle.
        assertSame(CourseSites.PIPE, next(at(3005, 3935), false, false, 0, xp + 200).waypoint);
    }

    @Test
    void ropeFallNeedsRopeEvenWhenReturningNextToStones() {
        tick(3005, 3952, 100000);
        assertSame(CourseSites.LADDER, tick(3005, 10355, 100000).waypoint);
        assertSame(CourseSites.LADDER, tick(3005, 10362, 100000).waypoint);
        assertSame(CourseSites.ROPE, tick(3005, 3962, 100000).waypoint);
        assertSame(CourseSites.ROPE, tick(3005, 3953, 100000).waypoint);
        assertSame(CourseSites.STONES, tick(3005, 3958, 100020).waypoint);
        assertSame(CourseSites.STONES, tick(2999, 3960, 100020).waypoint);
        assertSame(CourseSites.STONES, tick(3002, 3960, 100020).waypoint);
        assertSame(CourseSites.LOG, tick(2996, 3960, 100040).waypoint);
    }

    @Test
    void logFallDoesNotRepeatTheStonesOrTheRope() {
        tick(3002, 3945, 100000);
        assertSame(CourseSites.LADDER, tick(2999, 10345, 100000).waypoint);
        assertSame(CourseSites.LADDER, tick(3005, 10362, 100000).waypoint);
        assertSame(CourseSites.LOG, tick(3005, 3962, 100000).waypoint);
        assertSame(CourseSites.LOG, tick(3002, 3945, 100000).waypoint);
        assertSame(CourseSites.ROCKS, tick(2994, 3945, 100020).waypoint);
    }

    @Test
    void availabilityTakesPriorityUntilClaimedEvenOnFinalLap() {
        WorldPoint finish = at(2993, 3933);
        assertEquals("Tag the dispenser", next(finish, true, true, 49, 100000).title);
        assertEquals("Tag the dispenser", next(at(3005, 3935), true, true, 49, 100000).title);
        assertEquals("Redeem before leaving", next(at(3005, 3935), false, true, 50, 100000).title);
        assertSame(Course.EXIT, next(at(3005, 3935), false, true, 0, 110500));
        assertEquals(List.of(23552, 23554), Course.EXIT.waypoint.objects);
    }

    @Test
    void lootChecksApplyToStartingAndClaimingButNotRedeeming() {
        WorldPoint dispenser = at(3005, 3935);
        Step tag = guide(dispenser, true, true, 49);
        Step redeem = guide(dispenser, false, true, 50);
        assertSame(tag.waypoint, redeem.waypoint);
        assertTrue(Course.needsLootSetup(guide(dispenser, false, false, 0)));
        assertTrue(Course.needsLootSetup(tag));
        assertFalse(Course.needsLootSetup(redeem));
        assertFalse(Course.needsLootSetup(guide(at(3005, 3952), false, false, 0)));
        assertFalse(Course.needsLootSetup(Course.EXIT));
    }

    @Test
    void urgentExitPreservesOnlyRequiredCrossings() {
        Step underground = guide(at(3005, 10362), false, false, 20);
        Step rocks = guide(at(2994, 3937), false, false, 20);
        assertSame(underground, Course.exitFrom(underground));
        assertSame(rocks, Course.exitFrom(rocks));
        assertSame(Course.EXIT, Course.exitFrom(guide(at(3005, 3958), false, false, 20)));
        assertSame(Course.EXIT, Course.exitFrom(guide(at(3005, 3935), true, true, 20)));
        assertSame(Course.EXIT, Course.exitFrom(guide(at(3005, 3935), false, true, 20)));
    }

    @ParameterizedTest
    @CsvSource({"1,200", "10,200", "11,210", "50,210", "51,220", "100,220", "101,230", "150,230"})
    void redeemTiersApplyToEveryTicket(int tickets, int rate) {
        Step s = guide(at(3005, 3935), false, true, tickets);
        assertTrue(s.instruction.contains(rate + " each"));
        assertTrue(s.instruction.replace(",", "").contains(tickets * rate + " XP"));
    }

    @Test
    void leavingUsesReachableTargetsAndAllowsBypassingTheDispenserAtGate() {
        assertSame(CourseSites.LADDER, guide(at(3005, 10362), false, true, 20).waypoint);
        assertSame(CourseSites.ROCKS, guide(at(2994, 3937), false, true, 20).waypoint);
        assertSame(Course.EXIT, guide(at(2998, 3931), true, true, 20));
        assertEquals(at(2998, 3931), Course.EXIT.waypoint.tile);
    }

    @Test
    void separatesFenceFromExteriorWildernessAndClearsOnExit() {
        assertFalse(Course.inside(null));
        assertFalse(Course.inside(new WorldPoint(2998, 3931, 1)));
        assertFalse(Course.inside(at(2998, 3916)));
        assertFalse(Course.inside(at(2998, 3930)));
        assertFalse(Course.inside(at(2990, 3933)));
        assertFalse(Course.inside(at(2987, 3941)));
        assertFalse(Course.inside(at(2991, 3947)));
        assertFalse(Course.inside(at(3008, 3961)));
        assertFalse(Course.inside(at(3008, 10362)));
        assertTrue(Course.inside(at(2988, 3941)));
        assertTrue(Course.inside(at(3009, 3955)));
        assertTrue(Course.inside(at(3005, 10363)));
        tick(3004, 3950, 100000);
        assertNull(tick(2998, 3916, 100000));
        assertSame(CourseSites.PIPE, tick(2998, 3931, 100000).waypoint);
    }
}
