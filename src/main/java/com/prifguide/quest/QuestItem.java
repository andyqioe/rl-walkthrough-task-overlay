package com.prifguide.quest;

/** A requirement as shown by Quest Helper, including its quantity or choice of alternatives. */
public final class QuestItem {
    public enum Scope { STEP, SECTION, QUEST }
    public enum Status { MISSING, UNKNOWN, MET }

    public final Scope scope;
    public final String label;
    public final Status status;
    /** Sprite identifier for a single item, or -1 for a note, group or unavailable ID. */
    public final int itemId;
    /** Required count, or zero if the helper supplies no exact quantity. */
    public final int quantity;
    public final String name;
    public final boolean mustBeEquipped;

    public QuestItem(Scope scope, String label, Status status) {
        this(scope, label, status, -1, 0, label, false);
    }

    public QuestItem(Scope scope, String label, Status status, int itemId, int quantity, String name,
                     boolean mustBeEquipped) {
        this.scope = scope;
        this.label = label;
        this.status = status;
        this.itemId = itemId;
        this.quantity = quantity;
        this.name = name;
        this.mustBeEquipped = mustBeEquipped;
    }
}
