package com.prifguide.quest;

import com.prifguide.data.Waypoint;

/** A single live instruction. No Quest Helper object crosses the client-thread boundary. */
public final class QuestGuidance {
    public final String name;
    public final String instruction;
    public final Waypoint waypoint;

    public QuestGuidance(String name, String instruction, Waypoint waypoint) {
        this.name = name;
        this.instruction = instruction;
        this.waypoint = waypoint;
    }
}
