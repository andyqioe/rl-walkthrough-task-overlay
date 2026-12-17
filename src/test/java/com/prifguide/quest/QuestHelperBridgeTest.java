package com.prifguide.quest;

import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestHelperBridgeTest {
    private static final WorldPoint KITCHEN = new WorldPoint(3206, 3214, 0);

    public static class Plugin {
        Quest selected = new Quest();
        boolean cutscene;
        int stops;
        public Plugin getQuestManager() { return this; }
        public Quest getSelectedQuest() { return selected; }
        public boolean isInCutscene() { return cutscene; }
        public void shutDownQuest(boolean refreshList) {
            assertFalse(refreshList);
            stops++;
            selected = null;
        }
    }

    public static class Quest {
        Step current = new Step();
        List<?> items;
        public List<?> getItemRequirements() { return items; }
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
        List<?> requirements;
        public List<?> getRequirements() { return requirements; }
        public Detailed getDefinedPoint() { return this; }
        public WorldPoint getWorldPoint() { return target; }
        public String getWorldTooltipText() { return "<col=ffffff>Cook</col>"; }
    }

    public static class Item {
        final String text;
        boolean hidden, equipped, met;
        Item(String text) { this.text = text; }
        public String getDisplayText() { return text; }
        public boolean mustBeEquipped() { return equipped; }
        public boolean isActualItem() { return true; }
        public boolean shouldDisplayText(Client client) { return !hidden; }
        public boolean check(Client client) { return met; }
    }

    public static class Food extends Item {
        Food(String text) { super(text); }
        public int getId() { return 1985; }
        public int getQuantity() { return 1; }
    }

    private final Plugin plugin = new Plugin();

    @Test void stepItemsTakePriorityAndRefreshWithoutCarryingOverOldChecks() throws Exception {
        Detailed step = new Detailed();
        Item gloves = new Item("1 x <col=ffffff>Gloves</col>");
        gloves.equipped = true;
        Item questGloves = new Item("1 x Gloves (equip)");
        questGloves.equipped = true;
        Item egg = new Item("1 x Egg");
        plugin.selected.items = List.of(egg, questGloves);
        step.requirements = List.of(new Object(), gloves);
        plugin.selected.current.active = step;
        QuestHelperBridge bridge = new QuestHelperBridge(null);
        QuestGuidance first = bridge.read(plugin, true);
        assertEquals(2, first.items.size());
        assertEquals("1 x Gloves (equip)", first.items.get(0).label);
        assertTrue(first.items.get(0).mustBeEquipped);
        assertEquals(-1, first.items.get(0).itemId);
        assertEquals(0, first.items.get(0).quantity);
        assertEquals("1 x Gloves", first.items.get(0).name);
        assertEquals(QuestItem.Scope.STEP, first.items.get(0).scope);
        assertEquals(QuestItem.Status.MISSING, first.items.get(0).status);
        assertEquals(QuestItem.Scope.QUEST, first.items.get(1).scope);
        egg.hidden = true;
        gloves.met = true;
        QuestGuidance updated = bridge.read(plugin, true);
        assertEquals(1, updated.items.size());
        assertEquals(QuestItem.Status.MET, updated.items.get(0).status);
        assertEquals(QuestItem.Status.MISSING, first.items.get(0).status);
        assertThrows(UnsupportedOperationException.class, updated.items::clear);
        plugin.selected = new Quest();
        assertTrue(bridge.read(plugin, true).items.isEmpty());
    }

    @Test void itemMetadataIsOptionalAndNeverChangesTheRequirementCheck() throws Exception {
        Item cheese = new Food("1 x <col=ffffff>Cheese</col> (multiple if you mess up)") {
            @Override public boolean check(Client client) { throw new IllegalStateException(); }
        };
        Item note = new Food("Some food") {
            @Override public boolean isActualItem() { return false; }
        };
        Item invalid = new Food("Unknown") {
            @Override public int getId() { return -1; }
            @Override public int getQuantity() { throw new IllegalStateException(); }
        };
        invalid.met = true;
        plugin.selected.items = List.of(cheese, note, invalid);
        List<QuestItem> items = QuestHelperBridge.read(plugin).items;
        assertEquals(3, items.size());
        assertEquals("1 x Cheese (multiple if you mess up)", items.get(0).label);
        assertEquals("Cheese (multiple if you mess up)", items.get(0).name);
        assertEquals(1985, items.get(0).itemId);
        assertEquals(1, items.get(0).quantity);
        assertFalse(items.get(0).mustBeEquipped);
        assertEquals(QuestItem.Status.UNKNOWN, items.get(0).status);
        assertEquals(QuestItem.Status.UNKNOWN, items.get(1).status);
        assertEquals(QuestItem.Status.MET, items.get(2).status);
        for (QuestItem item : items.subList(1, 3)) {
            assertEquals(-1, item.itemId);
            assertEquals(0, item.quantity);
            assertEquals(item.label, item.name);
        }
    }

    @Test void unavailableItemChecksLeaveInstructionsAndNavigationIntact() throws Exception {
        Detailed step = new Detailed();
        plugin.selected.current = step;
        step.requirements = List.of(new Item("Unknown") {
            @Override public boolean check(Client client) { throw new IllegalStateException(); }
        }, new Item("Hidden") {
            @Override public String getDisplayText() { throw new IllegalStateException(); }
        }, new Item("Some food") {
            @Override public boolean isActualItem() { return false; }
        });
        QuestGuidance live = QuestHelperBridge.read(plugin);
        assertEquals(2, live.items.size());
        assertTrue(live.items.stream().allMatch(item -> item.status == QuestItem.Status.UNKNOWN));
        assertEquals(KITCHEN, live.waypoint.tile);
        assertEquals("Read the diary.", live.instruction);
    }

    @Test void followsNewLeavesAndMovingTargetsIncludingAnonymousOverrides() throws Exception {
        Step parent = plugin.selected.current;
        Detailed leaf = new Detailed() {
            @Override public List<String> getText() { return List.of("Talk to the Cook."); }
        };
        parent.active = leaf;
        QuestGuidance first = QuestHelperBridge.read(plugin);
        assertEquals("Cook's Assistant", first.name);
        assertEquals("Read the diary. Talk to the Cook.", first.instruction);
        assertEquals("Talk to the Cook.", first.action);
        assertEquals("Cook", first.waypoint.label);
        assertEquals(KITCHEN, first.waypoint.tile);
        leaf.target = KITCHEN.dz(2);
        leaf.overlay = List.of(" <col=ff0000>Climb</col><br>upstairs. ", "", "Find   the egg.");
        QuestGuidance second = QuestHelperBridge.read(plugin);
        assertEquals("Read the diary. Climb upstairs. Find the egg.", second.instruction);
        assertEquals("Climb upstairs. Find the egg.", second.action);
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

    @Test void onlyDeselectionReleasesControlWhenStepsChange() throws Exception {
        assertNull(QuestHelperBridge.read(null));
        assertNull(QuestHelperBridge.read(new Object()));
        plugin.selected.current.active = null;
        QuestGuidance waiting = QuestHelperBridge.read(plugin);
        assertEquals("Read the diary.", waiting.instruction);
        assertEquals(waiting.instruction, waiting.action);
        assertNull(waiting.waypoint);
        plugin.selected.current = null;
        assertEquals("Cook's Assistant", QuestHelperBridge.read(plugin).name);
        assertNull(QuestHelperBridge.read(plugin).waypoint);
        plugin.selected = null;
        assertNull(QuestHelperBridge.read(plugin));
    }

    @Test void stopOnlyClosesTheDisplayedHelperOnce() throws Exception {
        String title = QuestHelperBridge.read(plugin).name;
        assertFalse(QuestHelperBridge.stop(null, title));
        assertFalse(QuestHelperBridge.stop(plugin, "Ernest the Chicken"));
        assertEquals(0, plugin.stops);
        assertEquals(title, QuestHelperBridge.read(plugin).name);
        assertTrue(QuestHelperBridge.stop(plugin, title));
        assertNull(QuestHelperBridge.read(plugin));
        assertFalse(QuestHelperBridge.stop(plugin, title));
        assertEquals(1, plugin.stops);
    }
}
