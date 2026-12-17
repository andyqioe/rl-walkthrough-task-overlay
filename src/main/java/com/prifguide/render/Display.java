package com.prifguide.render;

import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

public enum Display {
    HUD("Guidance overlay"), LEDGER("Ledger HUD"), INSTRUCTION("HUD instructions"),
    QUEST_ITEMS("Required quest items"), QUEST_WIDE("Quest-wide items on Ledger"),
    XP("Skill progress"), GP("Coin progress"),
    POINTS("Arena points"), COUNTS("Item and combat goals"),
    TRIP("Laps and tickets"), SUPPLIES("Food and gear"), RISK("PvP reminders"),
    BEARING("Destination and distance"), PATH("Walking path"), TILE("Target tile"),
    HIGHLIGHT("Objects and NPCs"), LABEL("Scene label"), MINIMAP("Minimap pointer"),
    MAP("World map pin"), CHECKED("Completed tasks"), LINKS("Guide and video links");

    final String label;
    Display(String label) { this.label = label; }

    public static Set<Display> read(String hidden) {
        EnumSet<Display> set = EnumSet.allOf(Display.class);
        if (hidden != null) {
            for (String name : hidden.split(",")) set.removeIf(d -> d.name().equals(name));
        }
        return set;
    }

    public static String hidden(Set<Display> visible) {
        return EnumSet.allOf(Display.class).stream().filter(d -> !visible.contains(d))
            .map(Enum::name).collect(Collectors.joining(","));
    }
}
