package com.prifguide.route;

import java.util.List;
import net.runelite.api.Quest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestAdvanceTest {
    private final Journey journey = new Journey();
    private final Step ernest = Route.lookup("mtaErnest");
    private final Step merlin = Route.lookup("mtaMerlin");

    private void open(Step step) {
        journey.select(step);
        journey.checkQuests(q -> false);
    }

    private void finish(Step step) {
        journey.checkQuests(q -> q == step.quest);
    }

    @Test void aLiveCompletionAdvancesOnceAndTracksTheNewQuest() {
        open(ernest);
        finish(ernest);
        assertTrue(journey.done().contains(ernest.id));
        assertFalse(journey.isManual(ernest));
        assertSame(merlin, journey.selected());
        Journey restored = Journey.load(journey.encode());
        assertSame(merlin, restored.selected());
        assertEquals(journey.done(), restored.done());
        finish(ernest);
        assertSame(merlin, journey.selected());
        finish(merlin);
        assertEquals("mtaGrail", journey.selected().id);
    }

    @Test void skipCheckedTasksAcrossChaptersAndStopOnAManualUncheck() {
        Step feud = Route.lookup("mtaFeud");
        for (String id : List.of("mtaDeal", "mtaTrader", "mtaCrabs"))
            journey.setFinished(Route.lookup(id), true);
        Step cook = Route.lookup("skCook");
        journey.setFinished(cook, false);
        open(feud);
        finish(feud);
        assertSame(cook, journey.selected());
        assertTrue(journey.isManual(cook));
        assertFalse(journey.done().contains(cook.id));
        journey.checkQuests(q -> fail("Manually reopened quests must stay manual"));
    }

    @Test void skipEveryVerifiedQuestRowButKeepItsIndependentObjective() {
        Step grail = Route.lookup("mtaGrail");
        open(grail);
        finish(grail);
        assertTrue(journey.done().containsAll(List.of("mtaGrail", "mtaEntrana")));
        assertEquals("mtaPrayer", journey.selected().id);
        assertFalse(journey.done().contains("mtaPrayer"));
        journey.checkQuests(q -> fail("Prayer still requires a manual check"));
    }

    @Test void reopeningAnotherRowOfTheSameQuestMakesItTheNextStop() {
        Step grail = Route.lookup("mtaGrail"), entrana = Route.lookup("mtaEntrana");
        journey.setFinished(entrana, false);
        open(grail);
        finish(grail);
        assertSame(entrana, journey.selected());
        assertTrue(journey.isManual(entrana));
        assertFalse(journey.done().contains(entrana.id));
    }

    @Test void everyQuestCanFinishOnTheFirstTickAfterStartingItsHelper() {
        for (List<Step> route : List.of(Route.MAIN, Route.EXTRAS)) {
            for (int i = 0; i < route.size(); i++) {
                Step step = route.get(i);
                if (step.quest == null) continue;
                Journey player = new Journey();
                player.select(step);
                assertFalse(player.checkQuest(step.quest, q -> false));
                player.checkQuests(q -> q == step.quest);
                Step expected = step.checkOnQuestFinish ? route.stream().skip(i + 1)
                    .filter(next -> next.quest != step.quest || !next.checkOnQuestFinish)
                    .findFirst().orElse(step) : step;
                assertSame(expected, player.selected(), step.id);
                assertEquals(step.checkOnQuestFinish, player.done().contains(step.id), step.id);
            }
        }
    }

    @Test void extrasAdvanceWithinExtrasAndNeverWrapToTheBeginning() {
        Step home = Route.lookup("grindHome");
        open(home);
        finish(home);
        assertEquals("grindContracts", journey.selected().id);
        Step last = Route.lookup("hpTemple");
        for (int i = Route.EXTRAS.indexOf(last) + 1; i < Route.EXTRAS.size(); i++)
            journey.setFinished(Route.EXTRAS.get(i), true);
        open(last);
        finish(last);
        assertTrue(journey.done().contains(last.id));
        assertSame(last, journey.selected());
        assertFalse(journey.done().contains("plan"));
    }

    @Test void anOldCompletionOrRestartNeverMovesTheCursor() {
        open(ernest);
        Journey restored = Journey.load(journey.encode());
        restored.beginQuestSync();
        restored.checkQuests(q -> q == ernest.quest);
        assertTrue(restored.done().contains(ernest.id));
        assertSame(ernest, restored.selected());
        journey.select(merlin);
        finish(merlin);
        assertSame(merlin, journey.selected());
        assertTrue(journey.done().contains(merlin.id));
    }

    @Test void stoppingWithoutFinishingAndCompletingABackgroundQuestStayPut() {
        open(ernest);
        String before = journey.encode();
        for (int tick = 0; tick < 10; tick++) journey.checkQuests(q -> false);
        assertEquals(before, journey.encode());
        open(merlin);
        finish(ernest);
        assertTrue(journey.done().contains(ernest.id));
        assertSame(merlin, journey.selected());
        assertFalse(journey.done().contains(merlin.id));
    }

    @Test void manualEditsAndRestoringAutomaticChecksAreNotNewCompletions() {
        open(ernest);
        journey.setFinished(ernest, true);
        finish(ernest);
        assertSame(ernest, journey.selected());
        journey.setFinished(ernest, false);
        finish(ernest);
        assertFalse(journey.done().contains(ernest.id));
        journey.resumeTracking(ernest);
        finish(ernest);
        assertTrue(journey.done().contains(ernest.id));
        assertSame(ernest, journey.selected());
    }

    @Test void aCompletionDuringLoginWaitsForUnresolvedQuestRows() {
        journey.select(ernest);
        journey.beginQuestSync();
        journey.checkQuests(q -> q == Quest.MERLINS_CRYSTAL);
        for (int i = 0; i < 5; i++) {
            journey.checkQuests(q -> q == ernest.quest || q == merlin.quest);
            assertNotSame(merlin, journey.selected());
        }
        assertTrue(journey.done().contains(merlin.id));
        assertEquals("mtaGrail", journey.selected().id);
    }
}
