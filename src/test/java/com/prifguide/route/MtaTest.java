package com.prifguide.route;

import com.prifguide.data.MtaSites;
import java.util.List;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.prifguide.route.TestPlayer.*;

class MtaTest {
    @Test void bankAndTrainingArenaAreDifferentRegions() {
        assertEquals(10057, MtaSites.BANKER.tile.getRegionID());
        assertEquals(10057, MtaSites.LUNDAIL.tile.getRegionID());
        assertTrue(MtaSites.BANKER.matchesNpc(1600));
        assertTrue(MtaSites.LUNDAIL.matchesNpc(1601));
        assertEquals(List.of(5959), MtaSites.BANK_LEVER.objects);
        assertEquals(List.of(23673), MtaSites.TELE_PORTAL.objects);
        assertEquals(List.of(23674), MtaSites.ENCHANT_PORTAL.objects);
        assertEquals(List.of(23675), MtaSites.ALCH_PORTAL.objects);
        assertEquals(List.of(23676), MtaSites.GRAVE_PORTAL.objects);
        assertEquals(13363, MtaSites.LOBBY.tile.getRegionID());
    }

    @Test void pointTotalsIncludeMudRuneAndAllFourWandTiers() {
        Facts f = facts(3364, 3318);
        int[] spell = {200, 200, 2000, 300};
        int[] after = {151, 151, 1515, 201};
        int[] wand = {831, 831, 8315, 1031};
        List<String> names = List.of("Tele", "Grave", "Enchant", "Alch");
        for (int i = 0; i < names.size(); i++) {
            Counter training = Route.lookup("mtaSpell").counters.get(i);
            Counter reserve = Route.lookup("mtaReserve").counters.get(i);
            Counter optional = Route.lookup("mtaWand" + names.get(i)).counters.get(0);
            assertSame(training.room, reserve.room);
            assertSame(reserve.room, optional.room);
            f.peaches = false;
            assertEquals(spell[i], training.target(f));
            assertEquals(spell[i] + after[i], reserve.target(f));
            assertEquals(wand[i], optional.target(f));
            f.peaches = true;
            assertEquals(0, training.target(f));
            assertEquals(after[i], reserve.target(f));
            assertEquals(wand[i] - spell[i], optional.target(f));
        }
    }

    @Test void useStairsForAllPurchasesAndSuppressPortalInsideRoom() {
        Facts f = facts(3363, 3318);
        for (String id : List.of("mtaSpell", "skPouch", "skMud", "endWand")) {
            f.point = new WorldPoint(3363, 3318, 0);
            assertSame(MtaSites.STAIRS, step(id, f).waypoint);
            f.point = new WorldPoint(3363, 3318, 1);
            assertSame(MtaSites.REWARDS, step(id, f).waypoint);
        }
        f.insideRoom = true;
        Step grave = step("mtaGrave", f);
        assertNull(grave.waypoint);
        assertEquals(15, grave.goal.level);
        assertEquals(200, grave.counters.get(0).target(f));
        assertEquals(Skill.PRAYER, step("mtaPrayer", f).goal.skill);
        assertEquals(43, step("mtaPrayer", f).goal.level);
    }

    @Test void newBagStepReusesTheDitchSafetyChecks() {
        Facts f = facts(3090, 3523);
        f.wild = f.bag = true;
        assertFalse(step("mtaUnpack", f).title.contains("Destroy"));
        f.point = new WorldPoint(3090, 3528, 0);
        assertTrue(step("mtaUnpack", f).title.contains("Destroy"));
        f.wild = false;
        assertFalse(step("mtaUnpack", f).title.contains("Destroy"));
    }

    @Test void completedGuideAndManualOverridesSurviveReload() {
        Journey j = new Journey();
        assertEquals(14, Route.CHAPTERS.size());
        assertEquals(Route.MAIN.size(), Route.CHAPTERS.values().stream().mapToInt(List::size).sum());
        for (Step s : Route.MAIN) {
            assertTrue(s.id.matches("[A-Za-z0-9_-]+"), s.id);
            assertTrue(Route.guideFor(s).endsWith("#" + s.group.anchor));
            j.setFinished(s, true);
        }
        for (Step s : Route.EXTRAS) j.setFinished(s, true);
        j.select(Route.lookup("endPvm"));
        j.setFinished(Route.lookup("pyramid"), false);
        Journey restored = Journey.load(j.encode());
        restored.observe(facts(3364, 3318));
        assertEquals(j.done(), restored.done());
        assertSame(j.selected(), restored.selected());
        assertTrue(restored.isManual(Route.lookup("pyramid")));
    }
}
