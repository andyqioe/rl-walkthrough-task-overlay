package com.prifguide.route;

import com.prifguide.data.FinaleSites;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FinaleTest {
    @Test void allFiveChaptersAreOrderedAndSurviveReopeningOneTask() {
        Journey journey = new Journey();
        assertEquals(List.of(Section.SLAYER, Section.SEVENTIES, Section.ELVES, Section.SAILING, Section.EPILOGUE),
            Finale.ALL.stream().map(s -> s.group).distinct().collect(Collectors.toList()));
        Set<String> ids = new HashSet<>();
        int last = -1;
        for (Step s : Finale.ALL) {
            assertTrue(s.id.startsWith("end") && ids.add(s.id), s.id);
            assertSame(s, Route.lookup(s.id));
            int index = Route.MAIN.indexOf(s);
            assertTrue(index > last, s.id);
            last = index;
            journey.setFinished(s, true);
        }
        journey = Journey.load(journey.encode());
        assertEquals(ids, journey.done());
        journey.select(Route.lookup("endElves"));
        journey.setFinished(journey.selected(), false);
        Journey restored = Journey.load(journey.encode());
        ids.remove("endElves");
        assertEquals(ids, restored.done());
        assertEquals("endElves", restored.selected().id);
    }

    @Test void unboostedElvenRequirementsHaveExactlyOneSeventyMeterEach() {
        EnumSet<Skill> skills = EnumSet.noneOf(Skill.class);
        for (Step s : Finale.ALL) {
            if (s.group == Section.SEVENTIES && s.goal != null && s.goal.level == 70 && !"endPiety".equals(s.id))
                assertTrue(skills.add(s.goal.skill), s.id);
        }
        assertEquals(EnumSet.of(Skill.AGILITY, Skill.CONSTRUCTION, Skill.FARMING, Skill.HERBLORE,
            Skill.HUNTER, Skill.MINING, Skill.SMITHING, Skill.WOODCUTTING), skills);
        assertEquals(Skill.DEFENCE, Route.lookup("endPiety").goal.skill);
    }

    @Test void gatesAndQuestStartsUseTheCorrectPlanes() {
        assertEquals(new WorldPoint(2343, 10361, 2), FinaleSites.FALLEN_MAN.tile);
        assertEquals(1, FinaleSites.VARGAS.tile.getPlane());
        assertEquals(1, FinaleSites.GHRIM.tile.getPlane());
        assertEquals(1, FinaleSites.URTAG.tile.getPlane());
        assertEquals(3, FinaleSites.NEST.tile.getPlane());
        assertEquals(1, FinaleSites.SCOUT.tile.getPlane());
        assertEquals(2, FinaleSites.JUNA.tile.getPlane());
        assertEquals(1, FinaleSites.SIAD.tile.getPlane());
        assertEquals(new WorldPoint(2853, 3236, 0), FinaleSites.JENKINS.tile);
        assertSame(FinaleSites.EDMOND, Route.lookup("endElves").waypoint);
        assertSame(FinaleSites.SCOUT, Route.lookup("endSerenRisk").waypoint);
        assertTrue(Route.MAIN.indexOf(Route.lookup("endSerenRisk")) < Route.MAIN.indexOf(Route.lookup("endSeren")));
    }

    @Test void boatSearchAreasAreNeverWalkingDestinations() {
        Set<String> offshore = Finale.ALL.stream().filter(s -> s.waypoint != null && s.waypoint.offshore)
            .map(s -> s.id).collect(Collectors.toSet());
        assertEquals(Set.of("endSalvage", "endBarracuda", "endLarge", "endLargeFinish", "endPirate",
            "endFrem", "endKraken", "endBird", "endBarbs", "endNarwhal"), offshore);
        for (String id : List.of("endKraken", "endBird", "endBarbs", "endNarwhal"))
            assertTrue(Route.lookup(id).waypoint.hasNpcs(), id);
        List<Integer> levels = List.of("endFifty", "endBarracuda", "endLarge", "endJenkins", "endLargeFinish",
            "endPirate", "endEighty", "endFrem", "endSailCape").stream()
            .map(id -> Route.lookup(id).goal).map(goal -> {
                assertEquals(Skill.SAILING, goal.skill);
                return goal.level;
            }).collect(Collectors.toList());
        assertEquals(List.of(50, 53, 59, 60, 64, 72, 80, 82, 99), levels);
    }

    @Test void combatGatesAndUnnotedStockUseGameIds() {
        Facts f = new Facts();
        Counter mentor = Route.lookup("endMentor").counters.get(0);
        assertEquals(Counter.Kind.COMBAT, mentor.kind);
        assertEquals(85, mentor.target(f));
        assertEquals(75, Route.lookup("endKonar").counters.get(0).target(f));
        stock("endTabs", ItemID.POH_TABLET_TELEPORTTOHOUSE, 250);
        stock("endNightshade", ItemID.STACKABLE_NIGHTSHADE, 20);
        stock("endSerenKit", ItemID.JEWL_NECKLACE_OF_PHOENIX, 15);
        stock("endFrem", ItemID.IRONWOOD_SEED, 2);
        stock("endFrem", ItemID.ROSEWOOD_SEED, 1);
        stock("endKraken", ItemID.BOTTLED_STORM, 2);
        stock("endBird", ItemID.SWIFT_ALBATROSS_FEATHER, 5);
        stock("endBarbs", ItemID.RAY_BARBS, 16);
        stock("endNarwhal", ItemID.NARWHAL_HORN, 1);
    }

    private static void stock(String step, int item, int quantity) {
        Counter counter = Route.lookup(step).counters.stream().filter(c -> c.item == item).findFirst().orElseThrow();
        assertEquals(Counter.Kind.ITEM, counter.kind, step);
        assertEquals(quantity, counter.target(new Facts()), step);
    }
}
