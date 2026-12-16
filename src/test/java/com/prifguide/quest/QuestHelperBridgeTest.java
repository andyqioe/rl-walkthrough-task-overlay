package com.prifguide.quest;

import java.util.List;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestHelperBridgeTest {
    private static final WorldPoint KITCHEN = new WorldPoint(3206, 3214, 0);

    public static class Plugin {
        Quest selected = new Quest();
        boolean cutscene;
        public Quest getSelectedQuest() { return selected; }
        public boolean isInCutscene() { return cutscene; }
    }

    public static class Quest {
        Step current = new Step();
        public String getDisplayedQuestName() { return "Cook's Assistant"; }
        public Step getCurrentStep() { return current; }
    }

    public static class Step {
        Step active = this;
        List<String> overlay;
        boolean allowed;
        public Step getActiveStep() { return active; }
        public List<String> getText() { return List.of("Read the diary."); }
        public List<String> getOverlayText() { return overlay; }
        public boolean isAllowInCutscene() { return allowed; }
    }

    public static class Detailed extends Step {
        WorldPoint target = KITCHEN;
        public Detailed getDefinedPoint() { return this; }
        public WorldPoint getWorldPoint() { return target; }
        public String getWorldTooltipText() { return "<col=ffffff>Cook</col>"; }
    }

    private final Plugin plugin = new Plugin();

    @Test void followsNewLeavesAndMovingTargetsIncludingAnonymousOverrides() throws Exception {
        Step parent = plugin.selected.current;
        Detailed leaf = new Detailed() {
            @Override public List<String> getText() { return List.of("Talk to the Cook."); }
        };
        parent.active = leaf;
        QuestGuidance first = QuestHelperBridge.read(plugin);
        assertEquals("Cook's Assistant", first.name);
        assertEquals("Read the diary. Talk to the Cook.", first.instruction);
        assertEquals("Cook", first.waypoint.label);
        assertEquals(KITCHEN, first.waypoint.tile);
        leaf.target = KITCHEN.dz(2);
        leaf.overlay = List.of(" <col=ff0000>Climb</col><br>upstairs. ", "", "Find   the egg.");
        QuestGuidance second = QuestHelperBridge.read(plugin);
        assertEquals("Read the diary. Climb upstairs. Find the egg.", second.instruction);
        assertEquals(KITCHEN.dz(2), second.waypoint.tile);
        assertEquals(KITCHEN, first.waypoint.tile);
        parent.active = new Step();
        QuestGuidance dialog = QuestHelperBridge.read(plugin);
        assertEquals("Read the diary.", dialog.instruction);
        assertNull(dialog.waypoint);
    }

    @Test void keepsTheActiveInstructionWithoutAnInvalidOrHiddenTarget() throws Exception {
        Detailed step = new Detailed();
        plugin.selected.current = step;
        plugin.cutscene = true;
        assertNull(QuestHelperBridge.read(plugin).waypoint);
        step.allowed = true;
        assertEquals(KITCHEN, QuestHelperBridge.read(plugin).waypoint.tile);
        for (WorldPoint target : new WorldPoint[]{null, new WorldPoint(0, 0, 0),
                new WorldPoint(16384, 3200, 0), KITCHEN.dz(4), KITCHEN.dz(-1)}) {
            step.target = target;
            QuestGuidance guidance = QuestHelperBridge.read(plugin);
            assertNull(guidance.waypoint);
            assertEquals("Read the diary.", guidance.instruction);
        }
    }

    @Test void emptyLeafInheritsOnlyTheInstruction() throws Exception {
        Detailed parent = new Detailed();
        plugin.selected.current = parent;
        parent.active = new Step() {
            @Override public List<String> getText() { return List.of("<br />"); }
        };
        QuestGuidance guidance = QuestHelperBridge.read(plugin);
        assertEquals("Read the diary.", guidance.instruction);
        assertNull(guidance.waypoint);
    }

    @Test void missingQuestOrCurrentStepReleasesControl() throws Exception {
        assertNull(QuestHelperBridge.read(null));
        assertNull(QuestHelperBridge.read(new Object()));
        plugin.selected.current.active = null;
        assertNull(QuestHelperBridge.read(plugin));
        plugin.selected.current = null;
        assertNull(QuestHelperBridge.read(plugin));
        plugin.selected = null;
        assertNull(QuestHelperBridge.read(plugin));
    }
}
