package com.prifguide;

import com.prifguide.route.Facts;
import com.prifguide.route.JourneyTest;
import java.lang.reflect.Proxy;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FactsTest {
    private static ItemContainer inventory(Map<Integer, Integer> items) {
        return (ItemContainer) Proxy.newProxyInstance(ItemContainer.class.getClassLoader(),
            new Class<?>[]{ItemContainer.class}, (proxy, method, args) -> {
                if (method.getName().equals("contains")) return items.containsKey(args[0]);
                if (method.getName().equals("count")) return items.getOrDefault(args[0], 0);
                throw new AssertionError(method);
            });
    }

    @Test void readsRuneLiteInventoryEquipmentAndVarbits() {
        ItemContainer gear = inventory(Map.of(13121, 1, 1718, 1, 1540, 1, 544, 1, 542, 1));
        ItemContainer inv = inventory(Map.of(22586, 1, 29460, 48, 24598, 2, 24595, 4,
            3144, 8, 995, 260_123, 6970, 1, 946, 1, 24590, 3));
        Map<Integer, Integer> vars = Map.of(5305, 9740, 5963, 1, 10674, 1, 10675, 0, 10676, 1, 10688, 38);
        Client client = (Client) Proxy.newProxyInstance(Client.class.getClassLoader(), new Class<?>[]{Client.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "getSkillExperience":
                        assertNotEquals("OVERALL", ((Skill) args[0]).name());
                        return args[0] == Skill.AGILITY ? 737627 : 0;
                    case "getVarbitValue": return vars.getOrDefault(args[0], 0);
                    case "getItemContainer":
                        assertEquals(94, args[0]);
                        return gear;
                    default: throw new AssertionError(method);
                }
            });
        Facts f = RuneLiteReader.read(client, new WorldPoint(3005, 3935, 0), inv);
        assertEquals(10_000_123L, f.total());
        assertTrue(f.goalMet());
        assertTrue(f.kit.values().stream().allMatch(Boolean::booleanValue));
        assertTrue(f.open && f.bag && f.wild && f.paid && f.available && f.noted);
        assertEquals(48, f.tickets);
        assertEquals(38, f.streak);
        assertEquals(1, f.tops);
        assertEquals(8, f.restores);
        assertEquals(8, f.food);
        assertEquals(4, f.blighted);
    }

    @Test void alternativeFollowsOnlyInArenaHint() {
        Facts f = JourneyTest.facts(2780, 9560);
        assertEquals(11157, f.point.getRegionID());
        f.arenaHint = new WorldPoint(2801, 9567, 3);
        assertEquals(f.arenaHint, JourneyTest.step("alternative", f).waypoint.tile);
        f.arenaHint = new WorldPoint(3090, 3475, 0);
        assertNull(JourneyTest.step("alternative", f).waypoint);
        f.point = new WorldPoint(2809, 3193, 0);
        assertEquals("Cap’n Izzy", JourneyTest.step("alternative", f).waypoint.label);
    }
}
