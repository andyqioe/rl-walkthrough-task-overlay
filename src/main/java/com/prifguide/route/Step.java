package com.prifguide.route;

import com.prifguide.data.Waypoint;
import java.util.List;
import java.util.Objects;
import net.runelite.api.Experience;
import net.runelite.api.Quest;
import net.runelite.api.Skill;

/** A stable checklist ID with an instruction and optional navigation or training goals. */
public final class Step {
    public final String id, title, instruction;
    public final Section group;
    public final Waypoint waypoint;
    public final Goal goal;
    public final List<Counter> counters;
    public final Quest quest;
    public final boolean checkOnQuestFinish;

    private Step(String id, Section group, String title, String instruction, Waypoint waypoint, Goal goal) {
        this(id, group, title, instruction, waypoint, goal, List.of(), null, false);
    }

    private Step(String id, Section group, String title, String instruction, Waypoint waypoint, Goal goal,
                 List<Counter> counters, Quest quest, boolean checkOnQuestFinish) {
        this.id = id;
        this.group = group;
        this.title = title;
        this.instruction = instruction;
        this.waypoint = waypoint;
        this.goal = goal;
        this.counters = counters;
        this.quest = quest;
        this.checkOnQuestFinish = checkOnQuestFinish;
    }

    Step tracking(Counter... targets) {
        return new Step(id, group, title, instruction, waypoint, goal, List.of(targets), quest, checkOnQuestFinish);
    }

    Step quest(Quest quest) {
        return new Step(id, group, title, instruction, waypoint, goal, counters, Objects.requireNonNull(quest), true);
    }

    /** Offer the helper but leave independent objectives and deliberate stops to the player. */
    Step partOf(Quest quest) {
        return new Step(id, group, title, instruction, waypoint, goal, counters, Objects.requireNonNull(quest), false);
    }

    Step withoutWaypoint() { return redirect(title, instruction, null); }

    Step redirect(String heading, String text, Waypoint destination) {
        return new Step(id, group, heading, text, destination, goal, counters, quest, checkOnQuestFinish);
    }

    static Step note(String id, Section group, String title, String instruction) {
        return new Step(id, group, title, instruction, null, null);
    }

    static Step visit(String id, Section group, String title, String instruction, Waypoint destination) {
        return new Step(id, group, title, instruction, Objects.requireNonNull(destination), null);
    }

    static Step train(String id, Section group, String title, String instruction, Skill skill, int level) {
        return train(id, group, title, instruction, null, skill, level);
    }

    static Step train(String id, Section group, String title, String instruction,
                      Waypoint destination, Skill skill, int level) {
        return new Step(id, group, title, instruction, destination, new Goal(skill, level));
    }

    public static final class Goal {
        public final Skill skill;
        public final int level;

        private Goal(Skill skill, int level) {
            this.skill = Objects.requireNonNull(skill);
            if (level < 1 || level > Experience.MAX_REAL_LEVEL)
                throw new IllegalArgumentException("Invalid " + skill + " target " + level);
            this.level = level;
        }
    }
}
