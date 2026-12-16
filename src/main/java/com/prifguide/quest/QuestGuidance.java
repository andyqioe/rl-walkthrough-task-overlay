package com.prifguide.quest;

import com.prifguide.data.Waypoint;
import java.util.List;

/** A single live instruction. No Quest Helper object crosses the client-thread boundary. */
public final class QuestGuidance {
    public final String name;
    public final String instruction;
    public final Waypoint waypoint;
    public final List<QuestItem> items;

    public QuestGuidance(String name, String instruction, Waypoint waypoint) {
        this(name, instruction, waypoint, List.of());
    }

    public QuestGuidance(String name, String instruction, Waypoint waypoint, List<QuestItem> items) {
        this.name = name;
        this.instruction = instruction;
        this.waypoint = waypoint;
        this.items = List.copyOf(items);
    }
}
