package com.prifguide.route;

import com.prifguide.data.CourseSites;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.runelite.api.Quest;
import net.runelite.api.Skill;

/** Checklist and trip state are scoped to one RuneScape profile. */
public final class Journey {
    private static final int LOGIN_BATCH = 32;
    private static final Set<String> MILESTONES = Set.of("pyramid", "travel", "laps", "goal");
    private static final Set<String> TRIP = Set.of("kit", "food", "travel", "laps", "return", "bag", "sell", "store");
    private Step selected = Route.MAIN.get(0);
    private final Set<String> done = new LinkedHashSet<>();
    // For tracked steps, absence from done can mean either "not reached yet" or "explicitly unmarked".
    private final Set<String> manual = new LinkedHashSet<>();
    private final List<String> pendingQuests = new ArrayList<>();
    private final Deque<Quest> loginQuests = new ArrayDeque<>();
    // Only a quest seen unfinished on this selection can advance the walkthrough.
    private Step openQuestStep;
    private int nextQuest;
    private final Course course = new Course();
    private Facts latest;
    private int laps;
    private int target = 50;
    private int goldMillions = 10;
    private boolean later;

    public Step selected() { return selected; }
    public Set<String> done() { return Set.copyOf(done); }
    public int laps() { return laps; }
    public int target() { return target; }
    public int goldMillions() { return goldMillions; }
    public boolean later() { return later; }
    public Facts facts() { return latest; }

    public Step guidance() {
        return Route.resolve(selected, latest, course.direction(laps >= target), later);
    }

    public void observe(Facts f) {
        latest = f;
        boolean wasInside = course.active();
        if (course.observe(f.point, f.available, f.tickets, f.xp(Skill.AGILITY))) laps++;
        // A manual checkbox controls completion only. The route still follows the player.
        if (course.active() && "travel".equals(selected.id)) {
            selected = Route.lookup("laps");
        } else if (wasInside && !course.active() && "laps".equals(selected.id) && f.wild
            && f.point.getY() >= 3910 && f.point.getY() < CourseSites.EXIT.tile.getY()
            && Math.abs(f.point.getX() - CourseSites.EXIT.tile.getX()) <= 6) {
            selected = Route.lookup("return");
        }
        updateMilestones();
    }

    private void updateMilestones() {
        syncLapTarget();
        if (latest == null) return;
        if (latest.ready()) reached("pyramid");
        if (course.active()) reached("travel");
        if (latest.goalMet()) reached("goal");
    }

    public void select(Step step) {
        selected = step;
        openQuestStep = null;
        watchQuest(step);
    }

    private void watchQuest(Step step) {
        if (step.checkOnQuestFinish && !done.contains(step.id) && !manual.contains(step.id)
            && !pendingQuests.contains(step.id)) pendingQuests.add(step.id);
    }

    /** A fresh scan belongs to this login only. Never save the scan as player selections. */
    public void beginQuestSync() {
        openQuestStep = null;
        loginQuests.clear();
        Route.QUEST_TASKS.forEach((quest, ids) -> {
            if (ids.stream().anyMatch(id -> !done.contains(id) && !manual.contains(id))) loginQuests.add(quest);
        });
    }

    /** Keep live checks responsive while spreading the login script calls over several ticks. */
    public void checkQuests(Predicate<Quest> finished) {
        checkPending(finished);
        for (int i = 0; i < LOGIN_BATCH && !loginQuests.isEmpty(); i++)
            checkQuest(loginQuests.getFirst(), finished);
        if (openQuestStep == selected && done.contains(selected.id)) advanceAfterQuest();
    }

    private void advanceAfterQuest() {
        List<Step> route = Route.stepsFor(selected);
        for (int i = route.indexOf(selected) + 1; i < route.size(); i++) {
            Step next = route.get(i);
            if (done.contains(next.id)) continue;
            // Let the login scan resolve this row before deciding whether to skip it.
            if (next.checkOnQuestFinish && !isManual(next) && loginQuests.contains(next.quest)) return;
            select(next);
            return;
        }
        openQuestStep = null;
    }

    private void checkPending(Predicate<Quest> finished) {
        if (pendingQuests.isEmpty()) return;
        Quest current = pendingQuests.contains(selected.id) ? selected.quest : null;
        if (current != null) checkQuest(current, finished);
        if (pendingQuests.isEmpty()) return;
        if (nextQuest >= pendingQuests.size()) nextQuest = 0;
        Quest other = Route.lookup(pendingQuests.get(nextQuest++)).quest;
        if (other != current) checkQuest(other, finished);
    }

    /** Use the same journal check on a title click, helper start and game tick. */
    public boolean checkQuest(Quest quest, Predicate<Quest> finished) {
        if (finished.test(quest)) {
            completeQuest(quest);
            return true;
        }
        loginQuests.remove(quest);
        if (selected.quest == quest && openQuestStep != selected && pendingQuests.contains(selected.id))
            openQuestStep = selected;
        return false;
    }

    public void completeQuest(Quest quest) {
        // Resolve all verified rows before looking for the next task, just as on login.
        boolean allRows = loginQuests.remove(quest) || (openQuestStep == selected && selected.quest == quest);
        for (String id : Route.QUEST_TASKS.getOrDefault(quest, List.of())) {
            boolean pending = pendingQuests.remove(id);
            if (allRows || pending) reached(id);
        }
    }

    public void setGoldMillions(int millions) {
        if (millions == 10 || millions == 15 || millions == 20) goldMillions = millions;
    }

    public void checkAndAdvance(Step task) {
        setFinished(task, true);
        if (selected == task) move(1);
    }

    private void reached(String id) {
        if (!manual.contains(id)) done.add(id);
    }

    public boolean isManual(Step step) { return manual.contains(step.id); }

    private static boolean tracked(Step step) {
        return step.checkOnQuestFinish || MILESTONES.contains(step.id);
    }

    public void setFinished(Step step, boolean finished) {
        if (step == selected) openQuestStep = null;
        if (tracked(step)) manual.add(step.id);
        pendingQuests.remove(step.id);
        if (finished) done.add(step.id);
        else done.remove(step.id);
    }

    public void resumeTracking(Step step) {
        if (!manual.remove(step.id)) return;
        done.remove(step.id);
        watchQuest(step);
        updateMilestones();
    }

    public void move(int delta) {
        List<Step> list = Route.stepsFor(selected);
        int next = list.indexOf(selected) + delta;
        if (next >= 0 && next < list.size()) select(list.get(next));
    }

    public void adjust(int change) {
        laps = Math.max(0, laps + change);
        syncLapTarget();
    }

    public void setTarget(int newTarget) {
        if (newTarget < 1 || newTarget > 9999) return;
        target = newTarget;
        syncLapTarget();
    }

    private void syncLapTarget() {
        if (manual.contains("laps")) return;
        if (laps >= target) done.add("laps");
        else done.remove("laps");
    }

    public void repeat(boolean afterDeath) {
        if (!afterDeath && !later && target == 50) target = 100;
        later = later || !afterDeath;
        boolean rebuild = afterDeath && (latest == null || !latest.canFundTrip());
        if (rebuild) {
            done.remove("pyramid");
            manual.remove("pyramid");
        }
        done.removeAll(TRIP);
        manual.removeAll(TRIP);
        laps = 0;
        course.reset();
        selected = Route.lookup(rebuild ? "pyramid" : "kit");
    }

    public String encode() {
        return selected.id + "|" + target + "|" + laps + "|" + later + "|" + String.join(",", done)
            + "|" + goldMillions + "|" + String.join(",", manual)
            + (pendingQuests.isEmpty() ? "" : "|" + String.join(",", pendingQuests));
    }

    public static Journey load(String value) {
        Journey j = new Journey();
        if (value == null) return j;
        String[] fields = value.split("\\|", -1);
        // Fields 6–8 add the stretch target, manual overrides and pending quest tasks.
        if (fields.length < 5 || fields.length > 8) return j;
        try {
            int target = Integer.parseInt(fields[1]);
            int laps = Integer.parseInt(fields[2]);
            if (target < 1 || target > 9999 || laps < 0) return j;
            j.selected = Route.lookup(fields[0]);
            j.target = target;
            if (fields.length >= 6 && fields[5].matches("10|15|20")) j.setGoldMillions(Integer.parseInt(fields[5]));
            j.laps = laps;
            j.later = Boolean.parseBoolean(fields[3]);
            for (String id : fields[4].split(",")) {
                if (Route.lookup(id).id.equals(id)) j.done.add(id);
            }
            if (fields.length >= 7) {
                for (String id : fields[6].split(",")) {
                    if (tracked(Route.lookup(id))) j.manual.add(id);
                }
            }
            if (fields.length == 8) {
                for (String id : fields[7].split(",")) j.watchQuest(Route.lookup(id));
            }
            j.watchQuest(j.selected);
            return j;
        } catch (NumberFormatException ex) {
            return j;
        }
    }
}
