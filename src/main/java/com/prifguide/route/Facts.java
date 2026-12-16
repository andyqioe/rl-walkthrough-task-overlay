package com.prifguide.route;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;

/** Captured on the client thread. Never retain a live inventory or actor on the EDT. */
public final class Facts {
    public static final int PYRAMID_CASH = 160_000;
    public static final int ENTRY_FEE = 150_000;

    public final Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
    public final Map<String, Boolean> kit = new LinkedHashMap<>();
    public final Map<Counter, Integer> readings = new LinkedHashMap<>();
    public boolean peaches, insideRoom;
    public WorldPoint point, arenaHint;
    public int coins, stored, tops, food, blighted, restores, tickets, streak;
    public boolean wild, paid, available, open, bag, knife, noted;

    public int xp(Skill skill) { return xp.getOrDefault(skill, 0); }
    public int level(Skill skill) { return Math.min(99, Experience.getLevelForXp(xp(skill))); }
    public int agility() { return level(Skill.AGILITY); }
    public long total() { return (long) coins + stored; }
    public boolean ready() { return agility() >= 52 && coins >= PYRAMID_CASH; }
    boolean canFundTrip() { return agility() >= 52 && total() >= ENTRY_FEE; }
    boolean needsWithdrawal() { return canFundTrip() && coins < ENTRY_FEE; }
    public boolean goalMet() { return agility() >= 70 && total() >= 10_000_000; }
    public boolean canSell() {
        int thieving = level(Skill.THIEVING);
        return thieving >= 99 || (thieving >= 50 && agility() >= 50);
    }
}
