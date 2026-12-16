package com.prifguide.render;

import com.prifguide.route.Counter;
import com.prifguide.route.Facts;
import com.prifguide.route.Journey;
import com.prifguide.route.Section;
import com.prifguide.route.Step;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import net.runelite.api.Experience;
import net.runelite.api.Skill;

/** A snapshot shared by the scene, HUD and sidebar, including their common progress calculations. */
public final class View {
    final Facts facts;
    final Step selected, step;
    final Set<String> done;
    final int laps, target, goldMillions;
    final boolean later, manual;
    final Set<Display> show;
    final List<Meter> meters = new ArrayList<>();
    final String warning, bearing, tripInfo, supplies;

    public View(Journey j, Set<Display> show) {
        Facts f = j.facts();
        this.facts = f;
        this.selected = j.selected();
        this.step = j.guidance();
        this.show = Set.copyOf(show);
        done = j.done();
        manual = j.isManual(selected);
        laps = j.laps();
        target = j.target();
        goldMillions = j.goldMillions();
        later = j.later();
        boolean pyramid = "pyramid".equals(step.id);
        boolean wilderness = !selected.group.optional && selected.group.chapter() == Section.PREP;
        boolean course = "laps".equals(selected.id) || "return".equals(selected.id);
        if (show.contains(Display.XP)) {
            if (step.goal != null) skill(step.goal.skill, step.goal.level);
            else if (wilderness) skill(Skill.AGILITY, 70);
            if (step.group == Section.HP && (step.goal == null || step.goal.skill != Skill.HITPOINTS))
                skill(Skill.HITPOINTS, 36);
        }
        if (show.contains(Display.GP) && (wilderness || "alternative".equals(step.id))) {
            boolean fee = "food".equals(step.id) || "travel".equals(step.id);
            long gp = pyramid || fee ? f.coins : f.total();
            long goal = pyramid ? Facts.PYRAMID_CASH : fee ? Facts.ENTRY_FEE : goldMillions * 1_000_000L;
            String label = pyramid ? "Cash / 160k" : fee ? "Fee / 150k" : "GP / " + goldMillions + "m";
            meters.add(new Meter(Display.GP, label, number(gp), gp, goal));
        }
        if (show.contains(Display.TRIP) && course) {
            meters.add(new Meter(Display.TRIP, "Claimed laps", number(laps) + " / " + target, laps, target));
        }
        if (show.contains(Display.SUPPLIES) && "food".equals(selected.id) && !later) {
            meters.add(new Meter(Display.SUPPLIES, "Karambwans", f.food + " / 24", f.food, 24));
        }
        for (Counter counter : selected.counters) {
            Display type = counter.kind == Counter.Kind.POINTS ? Display.POINTS : Display.COUNTS;
            if (!show.contains(type)) continue;
            int target = counter.target(f);
            Integer current = f.readings.get(counter);
            if (target == 0) meters.add(new Meter(type, counter.label, "Unlocked", 1, 1));
            else meters.add(new Meter(type, counter.label, (current == null ? "—" : number(current))
                + " / " + number(target), current == null ? 0 : current, target));
        }
        warning = !show.contains(Display.RISK) ? null :
            ("bag".equals(selected.id) || "mtaUnpack".equals(selected.id)) ? "Public drops  •  Risk of item loss" :
            f.wild ? "PvP  •  Leave early if needed" :
            "travel".equals(selected.id) ? "Deep Wilderness  •  Items at risk" : null;
        bearing = bearing();
        supplies = supplies();
        tripInfo = show.contains(Display.TRIP) && course
            ? "Tickets " + f.tickets + "  ·  Streak " + f.streak + (f.paid ? "  ·  Paid" : "  ·  Unpaid")
            : null;
    }

    private void skill(Skill skill, int level) {
        int goal = Experience.getXpForLevel(level), xp = facts.xp(skill);
        String label = skill.getName() + " " + facts.level(skill) + "/" + level;
        meters.add(new Meter(Display.XP, label, xp >= goal ? "Reached" : number(goal - xp) + " XP left", xp, goal));
    }

    private String bearing() {
        if (step.waypoint == null || !show.contains(Display.BEARING)) return null;
        int tiles = facts.point.distanceTo2D(step.waypoint.tile);
        return step.waypoint.label + "  ·  " + (step.waypoint.tile.getPlane() != facts.point.getPlane()
            ? "plane " + step.waypoint.tile.getPlane() : tiles < 2 ? "here" : number(tiles) + " tiles");
    }

    private String supplies() {
        if (!show.contains(Display.SUPPLIES)) return null;
        if ("laps".equals(selected.id) || "travel".equals(selected.id)
            || ("food".equals(selected.id) && later)) {
            return "Food " + (facts.food + facts.blighted) + "  ·  Restore doses " + facts.restores;
        }
        if ("kit".equals(selected.id))
            return "Gear and knife  " + facts.kit.values().stream().filter(Boolean::booleanValue).count() + " / " + facts.kit.size();
        return null;
    }

    // Compare only the values drawn by Art.card. Step identity can change even while the player stands still.
    boolean sameCard(View previous, boolean sidebar) {
        if (previous == null || step.group != previous.step.group || !step.title.equals(previous.step.title)
            || !Objects.equals(instruction(sidebar), previous.instruction(sidebar))
            || !Objects.equals(warning, previous.warning) || !Objects.equals(bearing, previous.bearing)
            || !Objects.equals(tripInfo, previous.tripInfo) || !Objects.equals(supplies, previous.supplies)
            || meters.size() != previous.meters.size()) return false;
        for (int i = 0; i < meters.size(); i++) {
            Meter a = meters.get(i), b = previous.meters.get(i);
            if (a.type != b.type || !a.label.equals(b.label) || !a.value.equals(b.value) || a.fraction != b.fraction)
                return false;
        }
        return true;
    }

    String instruction(boolean sidebar) {
        return sidebar || show.contains(Display.INSTRUCTION) ? step.instruction : null;
    }

    static String number(long value) { return String.format(Locale.US, "%,d", value); }

    static final class Meter {
        final Display type;
        final String label, value;
        final double fraction;
        Meter(Display type, String label, String value, long amount, long goal) {
            this.type = type;
            this.label = label;
            this.value = value;
            fraction = Math.min(1.0, (double) amount / goal);
        }
    }
}
