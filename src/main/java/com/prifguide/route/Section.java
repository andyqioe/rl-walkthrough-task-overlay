package com.prifguide.route;

/** Each chapter has a compact sidebar title and an exact wiki anchor. */
public enum Section {
    PREP("Preparation", false),
    WILD("Wilderness", false),
    RETURN("After each trip", false),
    GRINDS("Other grinds", true),
    MASS("Mass worlds", true),
    HP("36 Hitpoints", true),
    MTA("MTA & Protect Melee", "MTA_and_Protect_Melee"),
    TEMPOROSS("Tempoross & prep", "Tempoross_and_Wintertodt_Setup"),
    WINTERTODT("Wintertodt", "Wintertodt"),
    SMITHING("Smithing & repairs", "Smithing_and_Renovations"),
    FARMING("Farming & building", "Farming_and_More_Construction!"),
    COMBATS("Combat quests", "Questing_for_Combats"),
    GLOVES("Barrows gloves", "Herblore_and_Barrows_Gloves"),
    RIFT("Guardians of the Rift", "Guardians_of_the_Rift"),
    SLAYER("Slayer", "Slayer"),
    SEVENTIES("70 Herblore & skills", "70_Herblore_and_Other_Skills"),
    ELVES("Song of the Elves", "Song_of_the_Elves"),
    SAILING("Sailing", "Sailing"),
    EPILOGUE("Epilogue & PvM", "Epilogue_and_PvM_Guide");

    public final String title;
    public final boolean optional;
    public final String anchor;

    Section(String title, boolean optional) {
        this.title = title;
        this.optional = optional;
        this.anchor = "Wilderness_Agility";
    }

    Section(String title, String anchor) {
        this.title = title;
        this.optional = false;
        this.anchor = anchor;
    }

    public Section chapter() {
        return this == WILD || this == RETURN || optional ? PREP : this;
    }

    public String chapterTitle() {
        return chapter() == PREP ? "Wilderness Agility" : title;
    }
}
