import com.prifguide.quest.QuestGuidance;
import com.prifguide.quest.QuestHelperBridge;
import com.prifguide.quest.QuestItem;
import com.prifguide.route.Route;
import com.prifguide.route.Step;
import com.questhelper.QuestHelperConfig;
import com.questhelper.QuestHelperPlugin;
import com.questhelper.managers.QuestContainerManager;
import com.questhelper.managers.QuestManager;
import com.questhelper.helpers.quests.cooksassistant.CooksAssistant;
import com.questhelper.helpers.quests.twilightspromise.TwilightsPromise;
import com.questhelper.helpers.quests.witchshouse.WitchsHouse;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.requirements.item.ItemRequirement;
import com.questhelper.requirements.item.ItemRequirements;
import com.questhelper.requirements.util.LogicType;
import com.questhelper.steps.ConditionalStep;
import com.questhelper.steps.DetailedQuestStep;
import com.questhelper.steps.NpcStep;
import com.questhelper.steps.ObjectStep;
import com.questhelper.steps.QuestStep;
import java.lang.reflect.Proxy;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.Item;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Quest;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.NpcChanged;
import net.runelite.api.events.NpcDespawned;
import static org.junit.jupiter.api.Assertions.*;

/** Loaded with the installed Hub JAR. Simulate selection without starting a game client. */
public final class QuestHelperScenario extends QuestHelperPlugin implements Callable<Void> {
    private static final class Cook extends CooksAssistant {
        QuestStep root;
        @Override public QuestStep getCurrentStep() { return root; }
    }

    private static final class Witch extends WitchsHouse {
        QuestStep root;
        @Override public QuestStep getCurrentStep() { return root; }
    }

    private static final class Twilight extends TwilightsPromise {
        QuestStep root;
        @Override public QuestStep getCurrentStep() { return root; }
    }

    private static final class Active extends ConditionalStep {
        Active(QuestHelper quest, QuestStep leaf) {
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
    private final QuestHelperConfig config = stub(QuestHelperConfig.class, Map.of(
        "highlightStyleNpcs", QuestHelperConfig.NpcHighlightStyle.OUTLINE,
        "highlightStyleObjects", QuestHelperConfig.ObjectHighlightStyle.NONE, "showMiniMapArrow", true));
    private Cook selected;
    private boolean cutscene;
    @Override public boolean isInCutscene() { return cutscene; }
    @Override public QuestHelperConfig getConfig() { return config; }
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
        checkWitchItems();
        checkLiveTargets();
        checkLaunches();
        return null;
    }

    private void checkLiveTargets() throws Exception {
        WorldPoint bazaar = new WorldPoint(1686, 3109, 0);
        WorldView world = stub(WorldView.class, Map.of("getPlane", 0, "isInstance", false));
        Player player = stub(Player.class, Map.of("getWorldView", world, "getWorldLocation", bazaar.dy(2)));
        Client client = stub(Client.class, Map.of("getTopLevelWorldView", world, "getLocalPlayer", player));
        QuestHelperBridge bridge = new QuestHelperBridge(client);
        Twilight quest = new Twilight();
        quest.setQuest(QuestHelperQuest.TWILIGHTS_PROMISE);
        quest.loadSteps();
        manager.active = quest;
        NpcStep pickpocket = (NpcStep) quest.getPanels().stream().flatMap(panel -> panel.getSteps().stream())
            .filter(step -> String.join(" ", step.getText()).contains("turquoise robes")).findFirst().orElseThrow();
        quest.root = new Active(quest, pickpocket);
        assertNull(bridge.read(this, false).entity);

        // Let the actual helper select the citizen and update its own target list via RuneLite events.
        Map<String, Object> position = new HashMap<>(Map.of("getId", 12929, "getWorldView", world,
            "getWorldLocation", bazaar.dx(-1)));
        position.put("getInteracting", null);
        NPC citizen = stub(NPC.class, position);
        pickpocket.onNpcChanged(new NpcChanged(citizen, null));
        QuestGuidance first = bridge.read(this, false);
        assertNotNull(first.entity);
        assertSame(citizen, first.entity.npc);
        assertTrue(first.entity.helperHighlights);
        assertTrue(first.entity.helperArrow);
        assertEquals(bazaar.dx(-1), first.entity.tile);
        position.put("getWorldLocation", bazaar.dx(-2));
        QuestGuidance moved = bridge.read(this, false);
        assertEquals(bazaar.dx(-2), moved.entity.tile);
        assertEquals(bazaar, moved.waypoint.tile);
        assertEquals(bazaar.dx(-1), first.entity.tile);
        cutscene = true;
        QuestGuidance hidden = bridge.read(this, false);
        assertNull(hidden.entity);
        assertNull(hidden.waypoint);
        cutscene = false;
        position.put("getWorldLocation", bazaar.dz(1));
        assertNull(bridge.read(this, false).entity);
        position.put("getWorldLocation", bazaar);
        pickpocket.onNpcDespawned(new NpcDespawned(citizen));
        assertNull(bridge.read(this, false).entity);
        assertEquals(bazaar, bridge.read(this, false).waypoint.tile);

        // An ObjectStep can have no fixed coordinate. The marker should exist only while the object does.
        ObjectStep search = new ObjectStep(quest, 50870, "Search the crate.");
        quest.root = new Active(quest, search);
        GameObject crate = stub(GameObject.class, Map.of("getId", 50870, "getWorldView", world,
            "getWorldLocation", bazaar.dx(3), "getPlane", 0));
        GameObjectSpawned spawn = new GameObjectSpawned();
        spawn.setGameObject(crate);
        search.onGameObjectSpawned(spawn);
        QuestGuidance found = bridge.read(this, false);
        assertNotNull(found.entity);
        assertSame(crate, found.entity.object);
        assertFalse(found.entity.helperHighlights);
        assertEquals(bazaar.dx(3), found.entity.tile);
        assertEquals(found.entity.tile, found.waypoint.tile);
        GameObject nearer = stub(GameObject.class, Map.of("getId", 50870, "getWorldView", world,
            "getWorldLocation", bazaar.dy(1), "getPlane", 0));
        spawn.setGameObject(nearer);
        search.onGameObjectSpawned(spawn);
        assertSame(nearer, bridge.read(this, false).entity.object);
        GameObjectDespawned despawn = new GameObjectDespawned();
        despawn.setGameObject(nearer);
        search.onGameObjectDespawned(despawn);
        assertSame(crate, bridge.read(this, false).entity.object);
        despawn.setGameObject(crate);
        search.onGameObjectDespawned(despawn);
        QuestGuidance gone = bridge.read(this, false);
        assertNull(gone.entity);
        assertNull(gone.waypoint);
        manager.active = null;
    }

    private static <T> T stub(Class<T> type, Map<String, Object> values) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            if (method.getName().equals("equals")) return proxy == args[0];
            if (!values.containsKey(method.getName())) throw new AssertionError(method);
            return values.get(method.getName());
        }));
    }

    private void checkItems() throws Exception {
        QuestHelperBridge bridge = new QuestHelperBridge(null);
        QuestStep bucket = selected.getPanels().get(0).getSteps().get(0);
        selected.root = new Active(selected, bucket);
        QuestContainerManager.getInventoryData().update(1, new Item[]{new Item(995, 1)});
        List<QuestItem> first = bridge.read(this, true).items;
        assertEquals(4, first.size());
        assertEquals("2 x Coins", first.get(0).label);
        assertEquals("Coins", first.get(0).name);
        assertEquals(2, first.get(0).quantity);
        assertEquals(995, first.get(0).itemId);
        assertFalse(first.get(0).mustBeEquipped);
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
        assertEquals(1927, next.get(3).itemId, "An alternate inventory match keeps the primary sprite");
        assertEquals(QuestItem.Status.MET, next.get(3).status, "Alternate bucket ID");
        assertEquals(QuestItem.Status.MISSING, first.get(0).status);
        assertTrue(bridge.read(this, false).items.isEmpty());

        QuestStep wheat = selected.getPanels().get(2).getSteps().get(0);
        selected.root = new Active(selected, wheat);
        QuestItem pot = bridge.read(this, true).items.get(0);
        assertEquals(QuestItem.Scope.SECTION, pot.scope);
        assertEquals("1 x Pot", pot.label);
        assertEquals(1931, pot.itemId);
        assertEquals(1, pot.quantity);

        DetailedQuestStep equipment = new DetailedQuestStep(selected, "Wear the gloves.");
        ItemRequirement gloves = new ItemRequirement("Gloves", 1059).equipped();
        gloves.setDisplayItemId(1065);
        equipment.addRequirement(gloves);
        selected.root = equipment;
        QuestItem gear = bridge.read(this, true).items.get(0);
        assertEquals(1065, gear.itemId);
        assertEquals("Gloves", gear.name);
        assertEquals("1 x Gloves (equip)", gear.label);
        assertTrue(gear.mustBeEquipped);

        DetailedQuestStep choice = new DetailedQuestStep(selected, "Choose an ingredient.");
        choice.addRequirement(new ItemRequirements(LogicType.OR, "",
            new ItemRequirement("Egg", 1944), new ItemRequirement("Milk", 33089)));
        selected.root = choice;
        QuestItem group = bridge.read(this, true).items.get(0);
        assertEquals("1 x Egg or 1 x Milk", group.label);
        assertEquals(group.label, group.name);
        assertEquals(-1, group.itemId, "The first choice cannot represent the group");
        assertEquals(0, group.quantity);
        assertEquals(QuestItem.Status.MET, group.status);
        choice.hideRequirements = true;
        assertTrue(bridge.read(this, true).items.stream().allMatch(i -> i.scope == QuestItem.Scope.QUEST));
    }

    private void checkWitchItems() throws Exception {
        Witch witch = new Witch();
        witch.setQuest(QuestHelperQuest.WITCHS_HOUSE);
        witch.loadSteps();
        manager.active = witch;
        List<QuestItem> items = QuestHelperBridge.read(this).items;
        assertEquals(3, items.size());
        assertEquals("Cheese (multiple if you mess up)", items.get(0).name);
        assertEquals(1985, items.get(0).itemId);
        assertEquals("Leather gloves", items.get(1).name);
        assertEquals(1059, items.get(1).itemId);
        assertTrue(items.get(1).mustBeEquipped);
        // Quest Helper gives its general combat advice an illustrative item ID.
        assertEquals(QuestItem.Status.UNKNOWN, items.get(2).status);
        assertEquals(-1, items.get(2).itemId);
        assertEquals(0, items.get(2).quantity);

        witch.root = witch.getPanels().stream().flatMap(panel -> panel.getSteps().stream())
            .filter(step -> String.join(" ", step.getText()).contains("mouse hole")).findFirst().orElseThrow();
        QuestContainerManager.getInventoryData().update(3, new Item[]{new Item(1985, 1), new Item(1059, 1)});
        items = QuestHelperBridge.read(this).items;
        assertEquals(4, items.size());
        assertEquals(QuestItem.Scope.STEP, items.get(0).scope);
        assertEquals(QuestItem.Status.MET, items.get(0).status);
        assertEquals(1985, items.get(0).itemId);
        assertEquals(QuestItem.Scope.STEP, items.get(1).scope);
        assertEquals(2410, items.get(1).itemId);
        assertEquals(QuestItem.Status.MISSING, items.get(1).status);
        assertEquals(QuestItem.Scope.QUEST, items.get(2).scope);
        assertEquals(QuestItem.Status.MISSING, items.get(2).status, "Carrying gloves does not equip them");
        QuestContainerManager.getInventoryData().update(4, new Item[]{new Item(1985, 1), new Item(2410, 1)});
        QuestContainerManager.getEquippedData().update(4, new Item[]{new Item(1059, 1)});
        items = QuestHelperBridge.read(this).items;
        assertEquals(QuestItem.Status.MET, items.get(1).status);
        assertEquals(QuestItem.Status.MET, items.get(2).status);
        manager.active = null;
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
