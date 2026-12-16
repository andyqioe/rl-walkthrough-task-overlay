package com.prifguide.route;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.runelite.api.Quest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestLoginTest {
    @Test void loginReadsEachEligibleQuestOnceAndChecksEveryMatchingRow() {
        Journey j = new Journey();
        Set<String> expected = new HashSet<>();
        Set<Quest> quests = EnumSet.noneOf(Quest.class);
        for (List<Step> route : List.of(Route.MAIN, Route.EXTRAS)) {
            for (Step step : route) {
                if (step.checkOnQuestFinish) {
                    expected.add(step.id);
                    quests.add(step.quest);
                }
            }
        }
        Set<Quest> queried = EnumSet.noneOf(Quest.class);
        Step selection = j.selected();
        j.beginQuestSync();
        for (int tick = 0; tick < 5; tick++) {
            int before = queried.size();
            j.checkQuests(quest -> {
                assertTrue(queried.add(quest), quest.getName());
                return true;
            });
            assertTrue(queried.size() - before <= 32);
        }
        assertEquals(quests, queried);
        assertEquals(expected, j.done());
        assertSame(selection, j.selected());
        j.checkQuests(q -> fail("The login scan has ended"));
        Journey restored = Journey.load(j.encode());
        restored.beginQuestSync();
        restored.checkQuests(q -> fail("Every eligible task was already checked"));
        assertEquals(j.encode(), restored.encode());
    }

    @Test void savedOverridesAndAnEditDuringTheScanWinAcrossRestarts() {
        Step home = Route.lookup("grindHome"), cook = Route.lookup("skCook"), doric = Route.lookup("skDoric");
        Journey j = new Journey();
        j.setFinished(home, false);
        j.setFinished(doric, true);
        Journey loaded = Journey.load(j.encode());
        loaded.beginQuestSync();
        loaded.setFinished(cook, false);
        drain(loaded, q -> q == Quest.DADDYS_HOME || q == Quest.COOKS_ASSISTANT);
        Journey restored = Journey.load(loaded.encode());
        assertEquals(Set.of("mtaMarlo", "mtaPlanks", doric.id), restored.done());
        assertTrue(restored.isManual(home));
        assertTrue(restored.isManual(cook));
        assertTrue(restored.isManual(doric));
        restored.resumeTracking(home);
        restored.checkQuests(q -> q == Quest.DADDYS_HOME);
        assertTrue(restored.done().contains(home.id));
        assertFalse(restored.done().contains(cook.id));
    }

    @Test void partialObjectivesAndOtherRecipeBranchesStayOpen() {
        Journey j = new Journey();
        j.beginQuestSync();
        drain(j, q -> q == Quest.HOLY_GRAIL || q == Quest.RECIPE_FOR_DISASTER__EVIL_DAVE);
        assertEquals(Set.of("mtaGrail", "mtaEntrana", "cqDave"), j.done());
        assertFalse(j.done().contains("mtaPrayer"));
        assertFalse(j.done().contains("cqCulinaromancer"));
    }

    @Test void pendingAndLoginChecksShareTheSameReadAndClearFinishedTasks() {
        Journey j = Journey.load("mtaWaterfall|100|55|true|watch|15|mtaTomb|mtaWaterfall,mtaFinish");
        j.beginQuestSync();
        Set<Quest> read = EnumSet.noneOf(Quest.class);
        drain(j, q -> {
            assertTrue(read.add(q), q.getName());
            return q == Quest.WATERFALL_QUEST;
        });
        assertEquals("mtaWaterfall", j.selected().id);
        assertEquals(Set.of("mtaWaterfall", "mtaFinish", "mtaPebble", "watch"), j.done());
        assertEquals(55, j.laps());
        assertEquals(100, j.target());
        assertEquals(15, j.goldMillions());
        assertTrue(j.later());
        Journey.load(j.encode()).checkQuests(q -> fail("Completed quests must leave the live queue"));
    }

    @Test void anInterruptedScanRestartsWithoutSavingUnselectedQuestsAsPending() {
        Journey j = new Journey();
        String before = j.encode();
        j.beginQuestSync();
        j.checkQuests(q -> false);
        assertEquals(before, j.encode());
        Journey next = Journey.load(j.encode());
        next.beginQuestSync();
        drain(next, q -> q == Quest.COOKS_ASSISTANT);
        assertEquals(Set.of("skCook"), next.done());
        next.checkQuests(q -> fail("Unfinished quests must not become live checks"));
        assertTrue(j.done().isEmpty());
    }

    private static void drain(Journey journey, Predicate<Quest> finished) {
        for (int tick = 0; tick < 5; tick++) journey.checkQuests(finished);
    }
}
