package com.prifguide.route;

import com.prifguide.data.MtaSites;
import com.prifguide.data.SkillingSites;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkillingTest {
    private static Step step(String id) {
        return Skilling.ALL.stream().filter(s -> s.id.equals(id)).findFirst().orElseThrow();
    }

    private static int position(String id) {
        return Skilling.ALL.indexOf(step(id));
    }

    private static void goal(String id, Skill skill, int level) {
        assertEquals(skill, step(id).goal.skill, id);
        assertEquals(level, step(id).goal.level, id);
    }

    @Test
    void eachTaskHasOneStableIdAndFitsTheInstructionPanel() {
        assertEquals(Skilling.ALL.size(), Skilling.ALL.stream().map(s -> s.id).distinct().count());
        for (Step s : Skilling.ALL) {
            assertTrue(s.id.startsWith("sk"), s.id);
            assertFalse(s.title.isBlank(), s.id);
            assertFalse(s.instruction.isBlank(), s.id);
            assertTrue(s.instruction.length() <= 170, s.id);
        }
    }

    @Test
    void earlyFletchingAndSteelAreSeparateInventoryGoals() {
        assertEquals(ItemID.ARROW_SHAFT, step("skShafts").counters.get(0).item);
        assertEquals(900, step("skShafts").counters.get(0).target(new Facts()));
        goal("skFeathers", Skill.FLETCHING, 10);
        assertTrue(position("skFeathers") < position("skTourist"));
        goal("skWillow", Skill.FLETCHING, 30);
        goal("skArrows", Skill.FLETCHING, 50);
        for (String id : List.of("skHeadless", "skTips", "skArrows"))
            assertEquals(15_000, step(id).counters.get(0).target(new Facts()));
        assertEquals(5, step("skSteel").counters.get(0).target(new Facts()));
        assertEquals(7, step("skSeven").counters.get(0).target(new Facts()));
    }

    @Test
    void preserveTheQuestBreakAndLateRewardCollection() {
        goal("skRiver", Skill.FISHING, 35);
        goal("skTempoross", Skill.FISHING, 53);
        goal("skTeakBurn", Skill.FIREMAKING, 50);
        goal("skWinter", Skill.CONSTRUCTION, 38);
        assertTrue(position("skWinter") < position("skEgg"));
        assertTrue(position("skEgg") < position("skBrazier"));
        goal("skBrazier", Skill.CONSTRUCTION, 50);
        goal("skFallback", Skill.CONSTRUCTION, 50);
        goal("skTithe65", Skill.FARMING, 65);
        assertTrue(position("skWait") < position("skTithe65"));
        assertTrue(position("skTithe65") < position("skLoot"));
        assertSame(SkillingSites.CART, step("skLoot").waypoint);
        assertTrue(Skilling.ALL.stream().filter(s -> s.waypoint == SkillingSites.CART)
            .allMatch(s -> s.group == Section.FARMING));
    }

    @Test
    void houseAndTrainingDestinationsUseTheCorrectFloors() {
        assertSame(MtaSites.REWARDS, step("skPouch").waypoint);
        assertSame(MtaSites.REWARDS, step("skMud").waypoint);
        assertTrue(step("skFactory").waypoint.objects.contains(9084));
        assertTrue(step("skFurnace").waypoint.objects.contains(9092));
        assertTrue(step("skTeaks").waypoint.objects.contains(40758));
        assertSame(SkillingSites.RIMMINGTON, step("skCentre").waypoint);
        assertSame(SkillingSites.HOSIDIUS, step("skPendant").waypoint);
        goal("skFoundry70", Skill.SMITHING, 70);
        goal("skContracts", Skill.CONSTRUCTION, 75);
        goal("skHomes82", Skill.CONSTRUCTION, 82);
    }

    @Test
    void houseBoostsRetainTheActualBuildingRequirements() {
        goal("skCarved", Skill.CONSTRUCTION, 51);
        goal("skCap", Skill.CONSTRUCTION, 54);
        goal("skToolFive", Skill.CONSTRUCTION, 55);
        goal("skBoost", Skill.CONSTRUCTION, 75);
        goal("skGallery", Skill.CONSTRUCTION, 80);
        goal("skBox", Skill.CONSTRUCTION, 81);
        goal("skPendant", Skill.CONSTRUCTION, 82);
        goal("skPoolHome", Skill.CONSTRUCTION, 65);
        goal("skMoney", Skill.CONSTRUCTION, 58);
        goal("skTeakArmour", Skill.CONSTRUCTION, 64);
        goal("skTeakDress", Skill.CONSTRUCTION, 62);
        goal("skTeakWardrobe", Skill.CONSTRUCTION, 60);
        goal("skTeakCarved", Skill.CONSTRUCTION, 69);
        goal("skTeakChest", Skill.CONSTRUCTION, 66);
        goal("skMahoganyArmour", Skill.CONSTRUCTION, 82);
        goal("skMahoganyDress", Skill.CONSTRUCTION, 80);
        goal("skMahoganyWardrobe", Skill.CONSTRUCTION, 78);
        goal("skMahoganyChest", Skill.CONSTRUCTION, 84);
    }

    @Test
    void portalShoppingListMatchesFourteenRecipesExcludingWatchtower() {
        Map<String, Integer> shopping = new HashMap<>();
        Map<String, Integer> recipes = new HashMap<>();
        for (String id : List.of("skRunes", "skElements"))
            for (Counter counter : step(id).counters)
                shopping.put(counter.label.toLowerCase(Locale.ROOT), counter.target(new Facts()));
        List<Step> portals = Skilling.ALL.subList(position("skSalve"), position("skTower"));
        assertEquals(14, portals.size());
        Pattern quantity = Pattern.compile("(\\d+) (air|water|earth|fire|law|soul|mind)\\b");
        for (Step portal : portals) {
            assertEquals(Skill.MAGIC, portal.goal.skill);
            assertTrue(portal.instruction.contains(portal.goal.level + " Magic"), portal.id);
            Matcher matcher = quantity.matcher(portal.instruction);
            while (matcher.find()) recipes.merge(matcher.group(2), Integer.parseInt(matcher.group(1)), Integer::sum);
        }
        assertEquals(Map.of("air", 1400, "water", 500, "earth", 700, "fire", 400,
            "law", 1800, "soul", 500, "mind", 200), recipes);
        assertEquals(recipes, shopping);
        goal("skTower", Skill.MAGIC, 58);
        assertNotEquals(step("skWatch").title, step("skTower").title);
        assertTrue(step("skTower").instruction.contains("200 earth and 200 law"));
    }
}
