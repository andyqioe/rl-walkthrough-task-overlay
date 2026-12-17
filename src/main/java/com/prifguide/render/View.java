package com.prifguide.render;

import com.prifguide.data.Waypoint;
import com.prifguide.quest.QuestGuidance;
import com.prifguide.quest.QuestItem;
import com.prifguide.render.ui.CardRow.Meter;
import com.prifguide.render.ui.Glyph;
import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.route.Counter;
import com.prifguide.route.Facts;
import com.prifguide.route.Journey;
import com.prifguide.route.Section;
import com.prifguide.route.Step;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import static com.prifguide.render.ui.Theme.*;

/** A snapshot shared by the scene, HUD and sidebar, including their common progress calculations. */
public final class View {
    public enum HelperStatus { UNAVAILABLE, READY, FINISHED }

    final Facts facts;
    final Step selected, step;
    final boolean followingQuest;
    final HelperStatus helperStatus;
    final List<QuestItem> questItems;
    final String title, instruction, action;
    final Waypoint waypoint;
    final WorldPoint sceneTarget;
    final Set<String> done;
    final int laps, target, goldMillions;
    final boolean later, manual;
    final Set<Display> show;
    final OverlayStyle style;
    final List<Meter> meters;
    final String warning, bearing, tripInfo, supplies;

    public View(Journey j, Set<Display> show) {
        this(j, new DisplaySettings(show, OverlayStyle.DEFAULT));
    }

    public View(Journey j, DisplaySettings settings) {
        this(j, settings, null, null);
    }

    public View(Journey j, DisplaySettings settings, QuestGuidance quest, WorldView world) {
        this(j, settings, quest, world, HelperStatus.READY);
    }

    public View(Journey j, DisplaySettings settings, QuestGuidance quest, WorldView world, HelperStatus helperStatus) {
        Facts f = j.facts();
        this.facts = f;
        this.selected = j.selected();
        this.step = j.guidance();
        show = settings.visible;
        style = settings.style;
        done = j.done();
        manual = j.isManual(selected);
        laps = j.laps();
        target = j.target();
        goldMillions = j.goldMillions();
        later = j.later();
        this.helperStatus = helperStatus;
        followingQuest = quest != null;
        questItems = followingQuest && show.contains(Display.QUEST_ITEMS) ? quest.items : List.of();
        title = followingQuest ? quest.name : step.title;
        instruction = followingQuest ? quest.instruction : step.instruction;
        action = followingQuest ? quest.action : instruction;
        waypoint = followingQuest ? quest.waypoint : step.waypoint;
        // A live target already uses this scene's coordinates, even inside a rotated room.
        if (waypoint == null || f.point == null) sceneTarget = null;
        else if (followingQuest && quest.entity != null) sceneTarget = quest.entity.tile;
        else sceneTarget = SceneTarget.resolve(world, f.point, waypoint.tile, followingQuest);
        bearing = bearing();
        warning = warning();
        if (followingQuest) {
            meters = List.of();
            supplies = tripInfo = null;
            return;
        }
        List<Meter> progress = new ArrayList<>();
        boolean pyramid = "pyramid".equals(step.id);
        boolean wilderness = !selected.group.optional && selected.group.chapter() == Section.PREP;
        boolean course = "laps".equals(selected.id) || "return".equals(selected.id);
        if (show.contains(Display.XP)) {
            if (step.goal != null) progress.add(skill(step.goal.skill, step.goal.level));
            else if (wilderness) progress.add(skill(Skill.AGILITY, 70));
            if (step.group == Section.HP && (step.goal == null || step.goal.skill != Skill.HITPOINTS))
                progress.add(skill(Skill.HITPOINTS, 36));
        }
        if (show.contains(Display.GP) && (wilderness || "alternative".equals(step.id))) {
            boolean fee = "food".equals(step.id) || "travel".equals(step.id);
            long gp = pyramid || fee ? f.coins : f.total();
            long goal = pyramid ? Facts.PYRAMID_CASH : fee ? Facts.ENTRY_FEE : goldMillions * 1_000_000L;
            String label = pyramid ? "Cash / 160k" : fee ? "Fee / 150k" : "GP / " + goldMillions + "m";
            progress.add(new Meter(GOLD, label, number(gp), gp, goal));
        }
        if (show.contains(Display.TRIP) && course) {
            progress.add(new Meter(BLUE, "Claimed laps", number(laps) + " / " + target, laps, target));
        }
        if (show.contains(Display.SUPPLIES) && "food".equals(selected.id) && !later) {
            progress.add(new Meter(MINT, "Karambwans", f.food + " / 24", f.food, 24));
        }
        for (Counter counter : selected.counters) {
            Display type = counter.kind == Counter.Kind.POINTS ? Display.POINTS : Display.COUNTS;
            if (!show.contains(type)) continue;
            progress.add(counterMeter(counter));
        }
        meters = List.copyOf(progress);
        supplies = supplies();
        tripInfo = show.contains(Display.TRIP) && course
            ? "Tickets " + f.tickets + "  ·  Streak " + f.streak + (f.paid ? "  ·  Paid" : "  ·  Unpaid")
            : null;
    }

    private String warning() {
        if (!show.contains(Display.RISK)) return null;
        if (!followingQuest && ("bag".equals(selected.id) || "mtaUnpack".equals(selected.id)))
            return "Public drops  •  Risk of item loss";
        if (facts.wild) return "PvP  •  Leave early if needed";
        return !followingQuest && "travel".equals(selected.id) ? "Deep Wilderness  •  Items at risk" : null;
    }

    private Meter skill(Skill skill, int level) {
        int goal = Experience.getXpForLevel(level), xp = facts.xp(skill);
        String label = skill.getName() + " " + facts.level(skill) + "/" + level;
        return new Meter(MINT, label, xp >= goal ? "Reached" : number(goal - xp) + " XP left", xp, goal,
            Glyph.SPARK, null);
    }

    private Meter counterMeter(Counter counter) {
        int target = counter.target(facts);
        Integer current = facts.readings.get(counter);
        Integer amount = target == 0 ? Integer.valueOf(1) : current;
        String value = target == 0 ? "Unlocked" : (current == null ? "—" : number(current)) + " / " + number(target);
        Color color = MINT;
        Glyph glyph = null;
        String shortLabel = null;
        if (counter.room != null) {
            switch (counter.room) {
                case TELE: glyph = Glyph.LAYERS; shortLabel = "Tele"; color = BLUE; break;
                case GRAVE: glyph = Glyph.SKULL; shortLabel = "Grave"; color = SOFT; break;
                case ENCHANT: glyph = Glyph.GEM; shortLabel = "Enchant"; break;
                case ALCH: glyph = Glyph.FLASK; shortLabel = "Alch"; color = GOLD; break;
            }
        }
        return new Meter(color, counter.label, value, amount, Math.max(1, target), glyph, shortLabel);
    }

    private String bearing() {
        if (sceneTarget == null || !show.contains(Display.BEARING)) return null;
        int tiles = facts.point.distanceTo2D(sceneTarget);
        return waypoint.label + "  ·  " + (sceneTarget.getPlane() != facts.point.getPlane()
            ? "plane " + sceneTarget.getPlane() : tiles < 2 ? "here" : number(tiles) + " tiles");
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

    static String number(long value) { return String.format(Locale.US, "%,d", value); }
}
