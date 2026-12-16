package com.prifguide.route;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.runelite.api.Quest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestTrackingTest {
    private final Step cook = Route.lookup("skCook");
    private final Step milk = Route.lookup("skMilk");

    @Test void onlySelectedQuestTasksFinishAndTheCurrentTaskDoesNotMove() {
        Journey j = new Journey();
        j.select(cook);
        j.checkQuests(q -> q == Quest.DORICS_QUEST);
        assertTrue(j.done().isEmpty());
        j.select(milk);
        Journey restored = Journey.load(j.encode());
        restored.checkQuests(q -> q == Quest.COOKS_ASSISTANT);
        assertEquals(Set.of(cook.id), restored.done());
        assertSame(milk, restored.selected());
        Journey again = Journey.load(restored.encode());
        assertEquals(restored.encode(), again.encode());
        again.checkQuests(q -> fail("Finished quests must leave the queue"));
        assertTrue(new Journey().done().isEmpty());
    }

    @Test void manualCheckAndReopenSurviveReselectionAndRestart() {
        Journey j = new Journey();
        j.select(cook);
        j.setFinished(cook, true);
        j = Journey.load(j.encode());
        assertTrue(j.isManual(cook));
        assertTrue(j.done().contains(cook.id));
        j.setFinished(cook, false);
        j = Journey.load(j.encode());
        j.select(cook);
        j.completeQuest(Quest.COOKS_ASSISTANT);
        j.checkQuests(q -> fail("An unchecked task must stay manual"));
        assertTrue(j.done().isEmpty());
        j.resumeTracking(cook);
        j.checkQuests(q -> q == Quest.COOKS_ASSISTANT);
        assertEquals(Set.of(cook.id), j.done());
        assertFalse(j.isManual(cook));
    }

    @Test void multipleVisitsShareOneReadAndRespectManualChoices() {
        Journey j = new Journey();
        Step start = Route.lookup("mtaWaterfall"), end = Route.lookup("mtaFinish");
        j.select(start);
        j.select(end);
        j.setFinished(end, false);
        AtomicInteger calls = new AtomicInteger();
        j.checkQuests(q -> {
            assertEquals(Quest.WATERFALL_QUEST, q);
            calls.incrementAndGet();
            return true;
        });
        assertEquals(1, calls.get());
        assertEquals(Set.of(start.id), j.done());
        assertTrue(j.isManual(end));
    }

    @Test void restoringAnOlderProfileTracksTheSelectedQuestWithoutCheckingOtherRows() {
        Journey j = Journey.load("skCook|100|55|false|watch|15|");
        assertSame(cook, j.selected());
        j.checkQuests(q -> true);
        assertEquals(Set.of("watch", cook.id), j.done());
        assertEquals(55, j.laps());
        assertEquals(15, j.goldMillions());
    }

    @Test void recipeBranchesFinishIndependently() {
        Journey j = new Journey();
        j.select(Route.lookup("skRfd"));
        j.select(Route.lookup("cqDave"));
        j.completeQuest(Quest.RECIPE_FOR_DISASTER);
        assertTrue(j.done().isEmpty());
        j.completeQuest(Quest.RECIPE_FOR_DISASTER__EVIL_DAVE);
        assertEquals(Set.of("cqDave"), j.done());
        j.completeQuest(Quest.RECIPE_FOR_DISASTER__ANOTHER_COOKS_QUEST);
        assertEquals(Set.of("skRfd", "cqDave"), j.done());
    }

    @Test void everyLinkedStepUsesItsOwnQuestAndManualObjectivesStayOpen() {
        Set<Quest> linked = EnumSet.noneOf(Quest.class);
        int automatic = 0, manual = 0;
        for (List<Step> tasks : List.of(Route.MAIN, Route.EXTRAS)) {
            for (Step task : tasks) {
                if (task.quest == null) {
                    assertFalse(task.checkOnQuestFinish, task.id);
                    continue;
                }
                linked.add(task.quest);
                Journey j = new Journey();
                j.select(task);
                j.checkQuests(q -> q == task.quest);
                assertEquals(task.checkOnQuestFinish, j.done().contains(task.id), task.id);
                if (task.checkOnQuestFinish) automatic++;
                else manual++;
            }
        }
        assertEquals(154, linked.size());
        assertEquals(200, automatic);
        assertEquals(18, manual);
        assertNull(milk.quest);
        assertNull(Route.lookup("mtaIkov").quest);
        assertEquals(Quest.HOLY_GRAIL, Route.lookup("mtaPrayer").quest);
        assertFalse(Route.lookup("mtaPrayer").checkOnQuestFinish);
    }

    @Test void checkingEarlierSelectionsCostsAtMostTwoReadsPerTick() {
        Journey j = new Journey();
        for (Step task : Route.MAIN) if (task.checkOnQuestFinish) j.select(task);
        j.select(cook);
        Set<Quest> seen = EnumSet.noneOf(Quest.class);
        for (int tick = 0; tick < 220; tick++) {
            Set<Quest> reads = EnumSet.noneOf(Quest.class);
            j.checkQuests(q -> {
                assertTrue(reads.add(q));
                seen.add(q);
                return false;
            });
            assertTrue(reads.contains(Quest.COOKS_ASSISTANT));
            assertTrue(reads.size() <= 2);
        }
        for (Step task : Route.MAIN) if (task.checkOnQuestFinish) assertTrue(seen.contains(task.quest), task.id);
    }
}
