package com.prifguide.route;

import net.runelite.api.Experience;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;

public final class TestPlayer {
    private TestPlayer() {}

    public static Facts facts(int x, int y) {
        Facts f = new Facts();
        f.point = new WorldPoint(x, y, 0);
        f.xp.put(Skill.AGILITY, Experience.getXpForLevel(52));
        f.xp.put(Skill.THIEVING, Experience.getXpForLevel(50));
        f.coins = 160_000;
        f.knife = true;
        f.food = 24;
        return f;
    }

    public static Step step(String id, Facts f) {
        Journey j = new Journey();
        j.select(Route.lookup(id));
        j.observe(f);
        return j.guidance();
    }
}
