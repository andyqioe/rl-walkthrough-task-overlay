package com.prifguide.route;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class JourneyTest {
    public static Facts facts(int x, int y) {
        Facts f = new Facts();
        f.point = new WorldPoint(x, y, 0);
        f.xp.put(Skill.AGILITY, Experience.getXpForLevel(52));
        f.xp.put(Skill.THIEVING, Experience.getXpForLevel(50));
        f.coins = 160_000;
        f.knife = true;
        f.food = 24;
        return f;
    }

    public static Step step(String id, Facts f) {
        Journey j = new Journey();
        j.select(Route.lookup(id));
        j.observe(f);
        return j.guidance();
    }

    @Test void uniqueTasksWithValidMapAndXpData() {
        Set<String> ids = new HashSet<>();
        Stream.concat(Route.MAIN.stream(), Route.EXTRAS.stream()).forEach(s -> {
            assertTrue(ids.add(s.id), s.id);
            assertSame(s, Route.lookup(s.id));
            assertFalse(s.instruction.isBlank());
            if (s.waypoint != null) {
                assertFalse(s.waypoint.label.isBlank());
                assertTrue(s.waypoint.tile.getX() > 0 && s.waypoint.tile.getY() > 0);
                assertTrue(s.waypoint.tile.getPlane() >= 0 && s.waypoint.tile.getPlane() < 4);
            }
            if (s.goal != null) assertTrue(s.goal.level > 0 && s.goal.level <= 99);
        });
        for (String group : Set.of("Other grinds", "Mass worlds", "36 Hitpoints")) {
            assertTrue(Route.EXTRAS.stream().anyMatch(s -> s.group.title.equals(group)));
        }
    }

    @Test void cashAndRealXpMustBothQualify() {
        Facts f = facts(3344, 2828);
        assertEquals(123660, f.xp(Skill.AGILITY));
        f.xp.put(Skill.AGILITY, 123659);
        assertFalse(f.ready());
        f.xp.put(Skill.AGILITY, 123660);
        f.stored = 10_000_000;
        f.coins--;
        assertFalse(f.ready());
        f.coins++;
        assertTrue(f.ready());
        assertFalse(f.goalMet());
        f.xp.put(Skill.AGILITY, 737627);
        assertTrue(f.goalMet());
        f.stored = 9_840_000;
        assertTrue(f.goalMet());
        f.coins--;
        assertFalse(f.goalMet());
        f.coins = Integer.MAX_VALUE;
        assertTrue(f.goalMet());
    }

    @Test void oneTripSurvivesWorldChangesAndRedemption() {
        Facts f = facts(3004, 3937);
        Journey j = new Journey();
        j.select(Route.lookup("travel"));
        f.wild = true;
        f.tickets = 90;
        j.observe(f);
        assertEquals("laps", j.selected().id);
        assertEquals(0, j.laps());
        f.tickets++;
        j.observe(f);
        j.observe(f);
        assertEquals(1, j.laps());
        j.disconnect();
        f.streak = 81;
        j.observe(f);
        f.tickets = 0;
        j.observe(f);
        f.tickets = 1;
        j.observe(f);
        assertEquals(2, j.laps());
        f.point = new WorldPoint(2998, 3916, 0);
        j.observe(f);
        assertEquals("return", j.selected().id);
        assertNotEquals("Course entrance", step("return", f).waypoint.label);
        j.repeat(false);
        assertEquals("kit", j.selected().id);
        assertEquals(100, j.target());
        assertTrue(j.later());
        assertEquals(0, j.laps());
        assertFalse(j.done().contains("travel"));
        f.coins = 0;
        j.observe(f);
        j.repeat(true);
        assertEquals("pyramid", j.selected().id);
        assertFalse(j.done().contains("pyramid"));
    }

    @Test void deathWithSavingsKeepsProgressAndPointsToTheCoffer() {
        Journey j = new Journey();
        Facts f = facts(3222, 3218);
        j.observe(f);
        f.coins = 0;
        f.stored = 150_000;
        j.observe(f);
        j.repeat(true);
        assertEquals("kit", j.selected().id);
        assertTrue(j.done().contains("pyramid"));
        assertEquals("LMS coffer", j.guidance().waypoint.label);
        f.coins = 150_000;
        f.stored = 0;
        j.observe(f);
        assertSame(Route.lookup("kit"), j.guidance());
    }

    @Test void stretchGoalDoesNotChangeRequiredMilestone() {
        Journey j = new Journey();
        j.select(Route.lookup("goal"));
        j.setGoldMillions(20);
        Facts f = facts(3139, 3634);
        f.coins = 0;
        f.stored = 10_000_000;
        f.xp.put(Skill.AGILITY, 737627);
        j.observe(f);
        assertTrue(j.done().contains("goal"));
        assertEquals(20, Journey.load(j.encode()).goldMillions());
    }

    @Test void profileRoundTripAndSafeReset() {
        Journey j = new Journey();
        j.setFinished(Route.lookup("watch"), true);
        j.select(Route.lookup("grindFish"));
        j.setTarget(143);
        j.adjust(29);
        assertEquals(j.encode(), Journey.load(j.encode()).encode());
        assertEquals("plan", Journey.load("bad|0|12|x|").selected().id);
        assertTrue(Journey.load(null).done().isEmpty());
        assertEquals(0, Journey.load("laps|100|bad|true|x").laps());
    }

    @Test void manualChoicesWinOverLiveMilestonesAcrossTicksAndReloads() {
        Facts above = facts(3004, 3937);
        above.xp.put(Skill.AGILITY, 737627);
        above.stored = 10_000_000;
        Facts below = facts(3090, 3475);
        below.coins = 0;
        Journey j = new Journey();
        j.adjust(j.target());
        j.observe(above);
        Set<String> milestones = Set.of("pyramid", "travel", "laps", "goal");
        assertEquals(milestones, j.done());
        for (String id : milestones) j.setFinished(Route.lookup(id), false);
        j = Journey.load(j.encode());
        j.observe(above);
        j.observe(below);
        j.observe(above);
        assertTrue(j.done().isEmpty());

        for (String id : milestones) j.setFinished(Route.lookup(id), true);
        j.adjust(-1);
        j.setTarget(150);
        j = Journey.load(j.encode());
        j.observe(below);
        assertEquals(milestones, j.done());
        assertFalse(below.goalMet());
        for (String id : milestones) j.resumeTracking(Route.lookup(id));
        j.observe(below);
        assertTrue(j.done().isEmpty());
        j.adjust(101);
        j.observe(above);
        assertEquals(milestones, j.done());
    }

    @Test void earlierSavesKeepChecksAndSettingsAfterSpendingCash() {
        Facts f = facts(3090, 3475);
        f.coins = 0;
        for (String suffix : new String[]{"", "|20"}) {
            Journey j = Journey.load("grindFish|125|11|true|watch,pyramid,goal,grindFish" + suffix);
            j.observe(f);
            assertEquals(Set.of("watch", "pyramid", "goal", "grindFish"), j.done());
            assertEquals(suffix.isEmpty() ? 10 : 20, j.goldMillions());
            assertEquals("grindFish", j.selected().id);
            assertEquals(125, j.target());
            assertEquals(11, j.laps());
            assertTrue(j.later());
            assertEquals(j.encode(), Journey.load(j.encode()).encode());
        }
    }

    @Test void explicitTripResetClearsOnlyRepeatableChoices() {
        Journey j = new Journey();
        for (String id : Set.of("pyramid", "watch", "goal", "grindFish", "kit", "travel", "laps"))
            j.setFinished(Route.lookup(id), true);
        j.repeat(false);
        j = Journey.load(j.encode());
        assertEquals(Set.of("pyramid", "watch", "goal", "grindFish"), j.done());
        assertFalse(j.isManual(Route.lookup("travel")));
        assertFalse(j.isManual(Route.lookup("laps")));
        assertTrue(j.isManual(Route.lookup("pyramid")));
        j.repeat(true);
        assertEquals(Set.of("watch", "goal", "grindFish"), j.done());
        assertFalse(j.isManual(Route.lookup("pyramid")));
        assertTrue(j.isManual(Route.lookup("goal")));
    }

    @Test void leverWebPaymentAndBagChecks() {
        Facts f = facts(3090, 3475);
        assertEquals("Edgeville lever", step("travel", f).waypoint.label);
        f.coins = 149_999;
        assertEquals("Shantay Pass", step("travel", f).waypoint.label);
        f.stored = 1000;
        assertEquals("LMS coffer", step("travel", f).waypoint.label);
        f.stored = 0;
        f.coins++;
        f.knife = false;
        assertTrue(step("travel", f).title.contains("knife"));
        f.point = new WorldPoint(3154, 3924, 0);
        assertEquals("Deserted Keep web", step("travel", f).waypoint.label);
        assertEquals("Return lever", step("return", f).waypoint.label);
        f.point = new WorldPoint(3005, 3935, 0);
        assertEquals("Pay for loot", step("laps", f).title);
        f.paid = true;
        f.bag = true;
        assertTrue(step("laps", f).title.startsWith("Open"));
        f.open = true;
        assertEquals("Pipe", step("laps", f).waypoint.label);
        f.available = true;
        assertEquals("Dispenser", step("laps", f).waypoint.label);
        f.open = false;
        f.point = new WorldPoint(2994, 3937, 0);
        assertEquals("Rocks", step("laps", f).waypoint.label);
        assertEquals("Rocks", step("return", f).waypoint.label);
    }

    @Test void bagInstructionsRequireWildFlagAndPosition() {
        Facts f = facts(3139, 3634);
        f.bag = true;
        assertTrue(step("bag", f).instruction.contains("Do not destroy"));
        f.wild = true;
        for (int y = 3520; y <= 3526; y++) {
            f.point = new WorldPoint(3090, y, 0);
            assertNotNull(step("bag", f).waypoint);
            assertFalse(step("bag", f).title.contains("Destroy"));
        }
        f.point = new WorldPoint(3090, 3528, 0);
        f.wild = false;
        assertFalse(step("bag", f).title.contains("Destroy"));
        f.wild = true;
        assertTrue(step("bag", f).title.contains("Destroy"));
        assertTrue(step("bag", f).instruction.contains("public"));
        f.bag = false;
        assertTrue(step("bag", f).instruction.contains("pick up"));
    }

    @Test void shopAccessAndDungeonPlanes() {
        Facts f = facts(2906, 3537);
        assertEquals("Pub trapdoor", step("sell", f).waypoint.label);
        f.xp.put(Skill.THIEVING, Experience.getXpForLevel(50) - 1);
        assertFalse(f.canSell());
        assertEquals(Skill.THIEVING, step("sell", f).goal.skill);
        f.xp.put(Skill.THIEVING, Experience.getXpForLevel(99));
        f.xp.put(Skill.AGILITY, 0);
        assertTrue(f.canSell());
        f.point = new WorldPoint(3061, 4985, 1);
        assertEquals(new WorldPoint(3051, 4974, 1), step("sell", f).waypoint.tile);
        assertEquals("Passageway", step("store", f).waypoint.label);
        f.point = new WorldPoint(2906, 3537, 0);
        assertEquals(new WorldPoint(3139, 3634, 0), step("store", f).waypoint.tile);
        f.noted = true;
        assertEquals("Edgeville bank", Route.resolve(Route.lookup("food"), f, null, true).waypoint.label);
    }

    @Test void manualUncheckDoesNotBlockClaimsOrTheReturnRoute() {
        Journey j = new Journey();
        Step travel = Route.lookup("travel");
        j.select(travel);
        j.setFinished(travel, false);
        j.setTarget(1);
        j = Journey.load(j.encode());
        Facts f = facts(3005, 3935);
        f.paid = f.wild = f.bag = true;
        j.observe(f);
        assertSame(Route.lookup("laps"), j.selected());
        assertFalse(j.done().contains("travel"));
        f.tickets = 1;
        j.observe(f);
        assertEquals("Redeem before leaving", j.guidance().title);
        j.setTarget(2);
        assertEquals("Open your looting bag", j.guidance().title);
        assertEquals(1, j.laps());
        j.setTarget(1);
        assertTrue(j.done().contains("laps"));
        f.tickets = 0;
        j.observe(f);
        assertSame(Course.EXIT, j.guidance());
        f.point = new WorldPoint(2998, 3929, 0);
        j.observe(f);
        assertSame(Route.lookup("return"), j.selected());
        assertFalse(j.done().contains("travel"));
    }

    @Test void resumingChecksUsesLastObservedFactsImmediately() {
        Journey j = new Journey();
        j.observe(facts(3090, 3475));
        Step pyramid = Route.lookup("pyramid");
        j.setFinished(pyramid, false);
        j.resumeTracking(pyramid);
        assertTrue(j.done().contains("pyramid"));
    }
}
