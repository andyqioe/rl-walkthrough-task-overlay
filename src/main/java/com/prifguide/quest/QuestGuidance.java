package com.prifguide.quest;

import com.prifguide.data.Waypoint;
import java.util.List;

/** A single live instruction. No Quest Helper object crosses the client-thread boundary. */
public final class QuestGuidance {
    public final String name;
    public final String instruction;
    /** The current step without any parent section introduction. */
    public final String action;
    public final Waypoint waypoint;
    /** Live RuneLite references stay on the client thread. Only the position goes into View. */
    public final QuestEntity entity;
    public final List<QuestItem> items;

    public QuestGuidance(String name, String instruction, Waypoint waypoint) {
        this(name, instruction, waypoint, List.of());
    }

    public QuestGuidance(String name, String instruction, Waypoint waypoint, List<QuestItem> items) {
        this(name, instruction, waypoint, null, items);
    }

    QuestGuidance(String name, String instruction, Waypoint waypoint, QuestEntity entity, List<QuestItem> items) {
        this(name, instruction, instruction, waypoint, entity, items);
    }

    QuestGuidance(String name, String instruction, String action, Waypoint waypoint, QuestEntity entity,
                  List<QuestItem> items) {
        this.name = name;
        this.instruction = instruction;
        this.action = action.isEmpty() ? instruction : action;
        this.waypoint = waypoint;
        this.entity = entity;
        this.items = List.copyOf(items);
    }
}
