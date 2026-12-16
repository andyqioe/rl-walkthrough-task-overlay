package com.prifguide.route;

import com.prifguide.data.PyramidSites;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PyramidTest {
    private Step at(int x, int y, int plane, int tops) {
        return Pyramid.guide(new WorldPoint(x, y, plane), tops, 0, 51);
    }

    private void check(Step step, int x, int y, int plane, int... ids) {
        assertEquals("pyramid", step.id);
        assertEquals(Skill.AGILITY, step.goal.skill);
        assertEquals(new WorldPoint(x, y, plane), step.waypoint.tile, step.title);
        assertArrayEquals(ids, step.waypoint.objects.stream().mapToInt(Integer::intValue).toArray());
    }

    @Test
    void desertApproachChangesAtThePassAndBothCarpetStops() {
        check(at(3304, 3117, 0, 0), 3302, 3116, 0, 4031);
        check(at(3304, 3115, 0, 0), 3311, 3109, 0);
        check(at(3352, 3002, 0, 0), 3348, 2942, 0);
        assertTrue(at(3304, 3115, 0, 0).waypoint.matchesNpc(17));
        assertTrue(at(3352, 3002, 0, 0).waypoint.matchesNpc(19));
        check(at(3400, 2917, 0, 0), 3335, 2828, 0, 11948);
    }

    @Test
    void bothRocksAndSimonAreSeparateDestinations() {
        check(at(3330, 2828, 0, 0), 3335, 2828, 0, 11948);
        check(at(3344, 2828, 0, 0), 3349, 2828, 0, 11949);
        check(at(3352, 2828, 0, 0), 3354, 2831, 0, 10857);
        check(at(3364, 2830, 0, 1), 3351, 2828, 0, 11949);
        check(at(3348, 2828, 0, 1), 3344, 2828, 0);
        check(at(3344, 2828, 0, 1), 3344, 2828, 0);
        assertSame(PyramidSites.SIMON, at(3344, 2828, 0, 1).waypoint);
        assertTrue(PyramidSites.SIMON.matchesNpc(5786));
        // A fall on the west side lands in the basin, not in Simon's camp.
        check(at(3349, 2840, 0, 0), 3354, 2831, 0, 10857);
    }

    @Test
    void starterGoalsAreIndependentAndRoundingUsesActualCoins() {
        WorldPoint base = new WorldPoint(3364, 2830, 0);
        assertTrue(Pyramid.guide(base, 0, 0, 52).instruction.contains("16 more tops"));
        assertTrue(Pyramid.guide(base, 0, 149_999, 52).instruction.contains("2 more tops"));
        assertTrue(Pyramid.guide(base, 0, 159_999, 52).instruction.contains("1 more top"));
        assertTrue(Pyramid.guide(base, 0, 160_000, 51).instruction.contains("52 Agility"));
        check(Pyramid.guide(base, 0, 160_000, 52), 3351, 2828, 0, 11949);
        check(Pyramid.guide(new WorldPoint(3344, 2829, 0), 0, 160_000, 52), 3337, 2828, 0, 11948);
        assertNull(Pyramid.guide(new WorldPoint(3333, 2829, 0), 0, 160_000, 52).waypoint);
    }

    @Test
    void firstRing() {
        check(at(3354, 2833, 1, 0), 3354, 2843, 1);
        check(at(3355, 2842, 1, 0), 3354, 2849, 1, 10865);
        check(at(3354, 2850, 1, 0), 3364, 2851, 1, 10860);
        check(at(3368, 2852, 1, 0), 3375, 2845, 1, 10868);
        check(at(3375, 2840, 1, 0), 3374, 2834, 1);
        check(at(3375, 2835, 1, 0), 3370, 2831, 1, 10882);
        check(at(3367, 2831, 1, 0), 3362, 2831, 1, 10886);
        check(at(3359, 2832, 1, 0), 3356, 2833, 1, 10857);
    }

    @Test
    void secondRing() {
        check(at(3357, 2835, 2, 0), 3356, 2837, 2, 10884);
        check(at(3356, 2841, 2, 0), 3356, 2847, 2, 10859);
        check(at(3357, 2849, 2, 0), 3360, 2849, 2, 10861);
        check(at(3364, 2850, 2, 0), 3370, 2849, 2);
        check(at(3370, 2849, 2, 0), 3372, 2846, 2);
        check(at(3373, 2846, 2, 0), 3372, 2839, 2, 10860);
        check(at(3372, 2836, 2, 0), 3370, 2833, 2, 10865);
        check(at(3369, 2833, 2, 0), 3364, 2833, 2, 10859);
        check(at(3363, 2834, 2, 0), 3358, 2835, 2, 10857);
    }

    @Test
    void thirdAndFourthRingsSwitchRegions() {
        check(at(3358, 2837, 3, 0), 3358, 2839, 3, 10865);
        check(at(3359, 2840, 3, 0), 3358, 2843, 3, 10888);
        check(at(3359, 2847, 3, 0), 3370, 2841, 3, 10859);
        check(at(3370, 2840, 3, 0), 3370, 2835, 3, 10868);
        check(at(3365, 2835, 3, 0), 3360, 2837, 3, 10857);
        check(at(3040, 4695, 2, 0), 3040, 4697, 2, 10859);
        check(at(3041, 4699, 2, 0), 3042, 4701, 2, 10865);
        check(at(3043, 4701, 2, 0), 3048, 4701, 2);
        check(at(3048, 4701, 2, 0), 3048, 4698, 2);
        check(at(3048, 4698, 2, 0), 3048, 4695, 2, 10859);
        check(at(3049, 4694, 2, 0), 3047, 4693, 2, 10865);
        check(at(3046, 4693, 2, 0), 3042, 4695, 2, 10857);
    }

    @Test
    void summitUsesInventoryAndWarnsIfTopWasSkipped() {
        check(at(3042, 4697, 3, 0), 3043, 4697, 3, 10851);
        check(at(3043, 4697, 3, 1), 3045, 4700, 3);
        check(at(3045, 4699, 3, 1), 3046, 4697, 3, 10859);
        check(at(3047, 4696, 3, 1), 3045, 4696, 3, 10855, 10856);
        assertTrue(at(3045, 4695, 3, 0).instruction.contains("without a sale"));
    }

    @Test
    void lowLevelFallbackFollowsTheDraynorRoofs() {
        WorldPoint village = new WorldPoint(3096, 3276, 0);
        Step start = Pyramid.guide(village, 0, 0, 1);
        check(start, 3103, 3279, 0, 11404);
        assertEquals(30, start.goal.level);
        int[][] landings = {
            {3100, 3279, 11405}, {3090, 3275, 11406}, {3093, 3266, 11430},
            {3088, 3261, 11630}, {3089, 3255, 11631}, {3097, 3257, 11632}
        };
        for (int[] row : landings) {
            Step next = Pyramid.guide(new WorldPoint(row[0], row[1], 3), 0, 0, 29);
            assertEquals(row[2], next.waypoint.objects.get(0));
        }
        assertEquals(52, Pyramid.guide(village, 0, 0, 30).goal.level);
    }
}
