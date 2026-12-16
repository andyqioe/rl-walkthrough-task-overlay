import com.prifguide.quest.QuestGuidance;
import com.prifguide.quest.QuestHelperBridge;
import com.prifguide.quest.QuestItem;
import com.prifguide.route.Route;
import com.prifguide.route.Step;
import com.questhelper.QuestHelperPlugin;
import com.questhelper.managers.QuestContainerManager;
import com.questhelper.managers.QuestManager;
import com.questhelper.helpers.quests.cooksassistant.CooksAssistant;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.item.ItemRequirements;
import com.questhelper.requirements.util.LogicType;
import com.questhelper.steps.ConditionalStep;
import com.questhelper.steps.DetailedQuestStep;
import com.questhelper.steps.QuestStep;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import net.runelite.api.Item;
import net.runelite.api.Quest;
import net.runelite.api.coords.WorldPoint;
import static org.junit.jupiter.api.Assertions.*;

/** Loaded with the installed Hub JAR. Simulate selection without starting a game client. */
public final class QuestHelperScenario extends QuestHelperPlugin implements Callable<Void> {
    private static final class Cook extends CooksAssistant {
        QuestStep root;
        @Override public QuestStep getCurrentStep() { return root; }
    }

    private static final class Active extends ConditionalStep {
        Active(Cook quest, QuestStep leaf) {
            super(quest, leaf);
            currentStep = leaf;
            started = true;
        }
    }

    public static final class Manager extends QuestManager {
        int starts, stops;
        QuestHelper active;
        @Override public void startUpQuest(QuestHelper helper, boolean openSidebar) {
            assertFalse(openSidebar);
            active = helper;
            starts++;
        }

        @Override public void shutDownQuest(boolean refreshList) {
            assertFalse(refreshList);
            active = null;
            stops++;
        }
    }

    private final Manager manager = new Manager();
    private Cook selected;
    @Override public QuestManager getQuestManager() { return manager; }
    @Override public QuestHelper getSelectedQuest() { return selected == null ? manager.active : selected; }

    @Override public Void call() throws Exception {
        assertNotSame(QuestHelperPlugin.class.getClassLoader(), QuestHelperBridge.class.getClassLoader());
        selected = new Cook();
        selected.setQuest(QuestHelperQuest.COOKS_ASSISTANT);
        selected.loadSteps();
        int count = 0;
        for (var panel : selected.getPanels()) {
            for (QuestStep step : panel.getSteps()) {
                selected.root = new Active(selected, step);
                QuestGuidance guidance = QuestHelperBridge.read(this);
                assertNotNull(guidance);
                assertEquals(selected.getDisplayedQuestName(), guidance.name);
                assertEquals(String.join(" ", step.getText()), guidance.instruction);
                assertEquals(((DetailedQuestStep) step).getDefinedPoint().getWorldPoint(), guidance.waypoint.tile);
                count++;
            }
        }
        assertEquals(11, count);
        checkItems();

        DetailedQuestStep dialog = new DetailedQuestStep(selected, "Read the dialogue.");
        selected.root = dialog;
        dialog.setOverlayText("Talk to the <col=ff0000>Cook</col>.");
        QuestGuidance guidance = QuestHelperBridge.read(this);
        assertEquals("Talk to the Cook.", guidance.instruction);
        assertNull(guidance.waypoint);

        WorldPoint kitchen = new WorldPoint(3206, 3214, 0);
        dialog.setWorldPoint(kitchen);
        assertEquals(kitchen, QuestHelperBridge.read(this).waypoint.tile);
        selected = null;
        assertNull(QuestHelperBridge.read(this));
        checkLaunches();
        return null;
    }

    private void checkItems() throws Exception {
        QuestHelperBridge bridge = new QuestHelperBridge(null);
        QuestStep bucket = selected.getPanels().get(0).getSteps().get(0);
        selected.root = new Active(selected, bucket);
        QuestContainerManager.getInventoryData().update(1, new Item[]{new Item(995, 1)});
        List<QuestItem> first = bridge.read(this, true).items;
        assertEquals(4, first.size());
        assertEquals("2 x Coins", first.get(0).label);
        assertEquals(QuestItem.Scope.STEP, first.get(0).scope);
        assertEquals(QuestItem.Status.MISSING, first.get(0).status);
        for (int i = 1; i < first.size(); i++) {
            assertEquals(QuestItem.Scope.QUEST, first.get(i).scope);
            assertEquals(selected.getItemRequirements().get(i - 1).getDisplayText(), first.get(i).label);
        }
        QuestContainerManager.getInventoryData().update(2, new Item[]{new Item(995, 2), new Item(33089, 1)});
        List<QuestItem> next = bridge.read(this, true).items;
        assertEquals(QuestItem.Status.MET, next.get(0).status);
        assertEquals("1 x Bucket of milk", next.get(3).label);
        assertEquals(QuestItem.Status.MET, next.get(3).status, "Alternate bucket ID");
        assertEquals(QuestItem.Status.MISSING, first.get(0).status);
        assertTrue(bridge.read(this, false).items.isEmpty());

        QuestStep wheat = selected.getPanels().get(2).getSteps().get(0);
        selected.root = new Active(selected, wheat);
        QuestItem pot = bridge.read(this, true).items.get(0);
        assertEquals(QuestItem.Scope.SECTION, pot.scope);
        assertEquals("1 x Pot", pot.label);

        DetailedQuestStep choice = new DetailedQuestStep(selected, "Choose an ingredient.");
        choice.addRequirement(new ItemRequirements(LogicType.OR, "",
            new ItemRequirement("Egg", 1944), new ItemRequirement("Milk", 33089)));
        selected.root = choice;
        QuestItem group = bridge.read(this, true).items.get(0);
        assertEquals("1 x Egg or 1 x Milk", group.label);
        assertEquals(QuestItem.Status.MET, group.status);
        choice.hideRequirements = true;
        assertTrue(bridge.read(this, true).items.stream().allMatch(i -> i.scope == QuestItem.Scope.QUEST));
    }

    private void checkLaunches() throws Exception {
        // Independently match by ID, except for the ten helpers that share the parent ID.
        Map<Quest, QuestHelperQuest> expected = new EnumMap<>(Quest.class);
        for (Quest quest : Quest.values()) {
            for (QuestHelperQuest helper : QuestHelperQuest.values()) {
                if (helper.getId() == quest.getId()) expected.put(quest, helper);
            }
        }
        expected.putAll(Map.of(
            Quest.RECIPE_FOR_DISASTER__ANOTHER_COOKS_QUEST, QuestHelperQuest.RECIPE_FOR_DISASTER_START,
            Quest.RECIPE_FOR_DISASTER__MOUNTAIN_DWARF, QuestHelperQuest.RECIPE_FOR_DISASTER_DWARF,
            Quest.RECIPE_FOR_DISASTER__WARTFACE__BENTNOZE, QuestHelperQuest.RECIPE_FOR_DISASTER_WARTFACE_AND_BENTNOZE,
            Quest.RECIPE_FOR_DISASTER__PIRATE_PETE, QuestHelperQuest.RECIPE_FOR_DISASTER_PIRATE_PETE,
            Quest.RECIPE_FOR_DISASTER__LUMBRIDGE_GUIDE, QuestHelperQuest.RECIPE_FOR_DISASTER_LUMBRIDGE_GUIDE,
            Quest.RECIPE_FOR_DISASTER__EVIL_DAVE, QuestHelperQuest.RECIPE_FOR_DISASTER_EVIL_DAVE,
            Quest.RECIPE_FOR_DISASTER__SKRACH_UGLOGWEE, QuestHelperQuest.RECIPE_FOR_DISASTER_SKRACH_UGLOGWEE,
            Quest.RECIPE_FOR_DISASTER__SIR_AMIK_VARZE, QuestHelperQuest.RECIPE_FOR_DISASTER_SIR_AMIK_VARZE,
            Quest.RECIPE_FOR_DISASTER__KING_AWOWOGEI, QuestHelperQuest.RECIPE_FOR_DISASTER_MONKEY_AMBASSADOR,
            Quest.RECIPE_FOR_DISASTER__CULINAROMANCER, QuestHelperQuest.RECIPE_FOR_DISASTER_FINALE));
        for (List<Step> tasks : List.of(Route.MAIN, Route.EXTRAS)) {
            for (Step step : tasks) {
                if (step.quest == null) continue;
                assertTrue(QuestHelperBridge.start(this, step.quest), step.id);
                assertNotNull(expected.get(step.quest), step.id);
                assertSame(expected.get(step.quest).getQuestHelper(), manager.active, step.id);
                int starts = manager.starts;
                assertTrue(QuestHelperBridge.start(this, step.quest));
                assertEquals(starts, manager.starts, "Restarted " + step.id);
            }
        }
        QuestHelper previous = manager.active;
        assertFalse(QuestHelperBridge.start(this, Quest.SHIELD_OF_ARRAV));
        assertSame(previous, manager.active);
        // The Hub normally binds the catalogue entry when it injects each helper.
        QuestHelperQuest.COOKS_ASSISTANT.getQuestHelper().setQuest(QuestHelperQuest.COOKS_ASSISTANT);
        assertTrue(QuestHelperBridge.start(this, Quest.COOKS_ASSISTANT));
        assertEquals("Cook's Assistant", getSelectedQuest().getDisplayedQuestName());
        assertFalse(QuestHelperBridge.start(this, Quest.DORICS_QUEST, false));
        assertSame(QuestHelperQuest.COOKS_ASSISTANT.getQuestHelper(), getSelectedQuest());
        assertFalse(QuestHelperBridge.stop(this, "Doric's Quest"));
        assertTrue(QuestHelperBridge.stop(this, "Cook's Assistant"));
        assertNull(getSelectedQuest());
        assertFalse(QuestHelperBridge.stop(this, "Cook's Assistant"));
        assertEquals(1, manager.stops);
        assertTrue(QuestHelperBridge.start(this, Quest.COOKS_ASSISTANT, false));
        assertSame(QuestHelperQuest.COOKS_ASSISTANT.getQuestHelper(), getSelectedQuest());
    }
}
