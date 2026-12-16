package com.prifguide.route;

/** Checklist membership is independent of the wording of a section heading. */
public enum Section {
    PREP("Preparation", false),
    WILD("Wilderness", false),
    RETURN("After each trip", false),
    GRINDS("Other grinds", true),
    MASS("Mass worlds", true),
    HP("36 Hitpoints", true);

    public final String title;
    public final boolean optional;

    Section(String title, boolean optional) {
        this.title = title;
        this.optional = optional;
    }
}
