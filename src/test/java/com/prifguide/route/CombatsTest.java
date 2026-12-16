package com.prifguide.route;

import com.prifguide.data.CombatSites;
import java.util.List;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CombatsTest {
    private static Step step(String id) {
        return Combats.ALL.stream().filter(s -> s.id.equals(id)).findFirst().orElseThrow();
    }

    private static void ordered(String... ids) {
        int last = -1;
        for (String id : ids) {
            int index = Combats.ALL.indexOf(step(id));
            assertTrue(index > last, id);
            last = index;
        }
    }

    private static void goal(String id, Skill skill, int level) {
        Step s = step(id);
        assertEquals(skill, s.goal.skill);
        assertEquals(level, s.goal.level);
    }

    private static int count(String id, int item) {
        return step(id).counters.stream().filter(c -> c.item == item).findFirst().orElseThrow().target(new Facts());
    }

    @Test void redCrabSupplyCoversWorstStartingXp() {
        int xp = Experience.getXpForLevel(39) - Experience.getXpForLevel(21);
        assertEquals(448, (xp + 63) / 64);
        assertTrue(count("cqOffcuts", ItemID.BRUT_FISH_CUTS) * 64 >= xp);
        goal("cqCrabs", Skill.HUNTER, 39);
        goal("cqJerboas", Skill.HUNTER, 43);
        goal("cqFalconry", Skill.HUNTER, 57);
        ordered("cqOffcuts", "cqTraps", "cqCrabs", "cqEagles", "cqJerboas", "cqFalconry", "cqReclaim", "cqBag");
    }

    @Test void trainingAndRewardOrder() {
        ordered("cqCooking", "cqGreegrees", "cqSpare", "cqDemon", "cqDaero", "cqKing", "cqScimitar",
            "cqStrength56", "cqAttack60", "cqStrength65", "cqAttack65", "cqBow", "cqRanged", "cqTokens");
        goal("cqCooking", Skill.COOKING, 70);
        goal("cqStrength56", Skill.STRENGTH, 56);
        goal("cqAttack60", Skill.ATTACK, 60);
        goal("cqStrength65", Skill.STRENGTH, 65);
        goal("cqAttack65", Skill.ATTACK, 65);
        goal("cqRanged", Skill.RANGED, 60);
        goal("cqDefence65", Skill.DEFENCE, 65);
        assertEquals(85, step("cqDream").counters.get(0).target(new Facts()));
    }

    @Test void emptyRetrievalServiceBeforeDanger() {
        ordered("cqStorage", "cqDen", "cqTorso", "cqPrayer", "cqWithdraw", "cqBarrows", "cqWeed");
        ordered("cqMirror", "cqRiftStorage", "cqPouch", "cqRepair", "cqRift65", "cqRegear", "cqThorgel", "cqDeath");
        assertTrue(step("cqTorso").instruction.contains("rune pouch"));
        assertTrue(step("cqMirror").instruction.contains("cyan"));
        assertSame(CombatSites.THORGEL, step("cqThorgel").waypoint);
        goal("cqHerblore30", Skill.HERBLORE, 30);
        goal("cqHerblore45", Skill.HERBLORE, 45);
        goal("cqFairy", Skill.HERBLORE, 57);
    }

    @Test void pearlCostsExcludeSeparateRepairFee() {
        goal("cqRift50", Skill.RUNECRAFT, 50);
        goal("cqRift65", Skill.RUNECRAFT, 65);
        goal("cqCraft", Skill.CRAFTING, 60);
        assertEquals(25, count("cqRepair", ItemID.ABYSSAL_PEARL));
        int cost = List.of("cqBoots", "cqRobe", "cqBottoms", "cqHat").stream()
            .mapToInt(id -> count(id, ItemID.ABYSSAL_PEARL)).sum();
        assertEquals(1350, cost);
        ordered("cqCatalytic", "cqDeath", "cqFinishLight", "cqHat", "cqTiara", "cqAttune");
        assertTrue(step("cqTiara").instruction.contains("gold tiara"));
    }

    @Test void remainingSevenRescuesAreMappedBeforeTheFinale() {
        for (String id : List.of("cqDwarf", "cqDave", "cqSkrach", "cqPete", "cqGuide", "cqKing", "cqAmik")) {
            assertSame(CombatSites.DINING_ROOM, step(id).waypoint);
            ordered(id, "cqCulinaromancer", "cqGloves");
        }
    }
}
