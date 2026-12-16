package com.prifguide.quest;

/** A requirement as shown by Quest Helper, including its quantity or choice of alternatives. */
public final class QuestItem {
    public enum Scope { STEP, SECTION, QUEST }
    public enum Status { MISSING, UNKNOWN, MET }

    public final Scope scope;
    public final String label;
    public final Status status;

    public QuestItem(Scope scope, String label, Status status) {
        this.scope = scope;
        this.label = label;
        this.status = status;
    }
}
