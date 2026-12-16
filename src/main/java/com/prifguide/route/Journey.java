package com.prifguide.route;

import com.prifguide.data.CourseSites;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.Skill;

/** Checklist and trip state are scoped to one RuneScape profile. */
public final class Journey {
    private static final Set<String> TRACKED = Set.of("pyramid", "travel", "laps", "goal");
    private static final Set<String> TRIP = Set.of("kit", "food", "travel", "laps", "return", "bag", "sell", "store");
    private Step selected = Route.MAIN.get(0);
    private final Set<String> done = new LinkedHashSet<>();
    // For tracked steps, absence from done can mean either "not reached yet" or "explicitly unmarked".
    private final Set<String> manual = new LinkedHashSet<>();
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

    public void disconnect() {
        course.reset();
        latest = null;
    }

    public void select(Step step) { selected = step; }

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

    public void setFinished(Step step, boolean finished) {
        if (TRACKED.contains(step.id)) manual.add(step.id);
        if (finished) done.add(step.id);
        else done.remove(step.id);
    }

    public void resumeTracking(Step step) {
        if (!manual.remove(step.id)) return;
        done.remove(step.id);
        updateMilestones();
    }

    public void move(int delta) {
        List<Step> list = Route.stepsFor(selected);
        int next = list.indexOf(selected) + delta;
        if (next >= 0 && next < list.size()) selected = list.get(next);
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
            + "|" + goldMillions + "|" + String.join(",", manual);
    }

    public static Journey load(String value) {
        Journey j = new Journey();
        if (value == null) return j;
        String[] fields = value.split("\\|", -1);
        // Older profiles predate the stretch target (field 6) and manual overrides (field 7).
        if (fields.length < 5 || fields.length > 7) return j;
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
            if (fields.length == 7) {
                for (String id : fields[6].split(",")) {
                    if (TRACKED.contains(id)) j.manual.add(id);
                }
            }
            return j;
        } catch (NumberFormatException ex) {
            return j;
        }
    }
}
