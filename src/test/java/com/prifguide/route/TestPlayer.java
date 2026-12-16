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

    public static Journey arenaJourney() {
        Journey journey = new Journey();
        Step spell = Route.lookup("mtaSpell");
        for (Step step : Route.MAIN) {
            if (step == spell) break;
            if (!step.id.equals("mtaWandRunes")) journey.setFinished(step, true);
        }
        journey.select(spell);
        Facts facts = facts(3364, 3316);
        facts.point = new WorldPoint(3364, 3316, 1);
        facts.xp.put(Skill.MAGIC, 254_400);
        facts.stored = 8_000_000;
        facts.coins = 1000;
        int[] balances = {351, 200, 3515, 273};
        for (int i = 0; i < balances.length; i++) facts.readings.put(spell.counters.get(i), balances[i]);
        journey.observe(facts);
        return journey;
    }

    public static Step step(String id, Facts f) {
        Journey j = new Journey();
        j.select(Route.lookup(id));
        j.observe(f);
        return j.guidance();
    }
}
