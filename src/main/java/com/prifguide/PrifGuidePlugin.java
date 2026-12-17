package com.prifguide;

import static com.prifguide.CharacterProgress.GROUP;
import com.prifguide.quest.QuestGuidance;
import com.prifguide.quest.QuestHelperBridge;
import com.prifguide.render.Art;
import com.prifguide.render.Display;
import com.prifguide.render.DisplaySettings;
import com.prifguide.render.GuideOverlay;
import com.prifguide.render.GuidePanel;
import com.prifguide.render.Markers;
import com.prifguide.render.View;
import com.prifguide.route.Facts;
import com.prifguide.route.Journey;
import com.prifguide.route.Step;
import java.util.function.Consumer;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginChanged;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@PluginDescriptor(name = "Prif Guide - UIM Walkthrough",
    description = "UIM checklists, waypoints and progress from Wilderness Agility through Prifddinas and Sailing",
    tags = {"uim", "agility", "guide", "prifddinas", "wilderness"})
public final class PrifGuidePlugin extends Plugin {
    private static final Logger LOG = LoggerFactory.getLogger(PrifGuidePlugin.class);
    @Inject private PluginManager plugins;
    @Inject private Client client;
    @Inject private ClientThread clientThread;
    @Inject private EventBus events;
    @Inject private ItemManager items;
    @Inject private ClientToolbar toolbar;
    @Inject private OverlayManager overlays;
    @Inject private ModelOutlineRenderer outlines;
    @Inject private WorldMapPointManager map;
    @Inject private ConfigManager config;

    // Lifecycle changes run on Swing. Client callbacks keep the activation that scheduled them.
    private volatile Session active;

    @Override protected void startUp() {
        Session session = new Session();
        for (Plugin plugin : plugins.getPlugins()) {
            if (QuestHelperBridge.PLUGIN.equals(plugin.getClass().getName()) && plugins.isPluginActive(plugin)) {
                session.questHelper = plugin;
                break;
            }
        }
        active = session;
        overlays.add(session.hud);
        overlays.add(session.markers);
        overlays.add(session.markers.minimap);
        toolbar.addNavigation(session.nav);
    }

    @Subscribe public void onPluginChanged(PluginChanged event) {
        Session session = active;
        Plugin plugin = event.getPlugin();
        if (session == null || !QuestHelperBridge.PLUGIN.equals(plugin.getClass().getName())) return;
        clientThread.invokeLater(() -> {
            if (session != active || (!event.isLoaded() && plugin != session.questHelper)) return;
            session.questHelper = event.isLoaded() ? plugin : null;
            session.warned = false;
            session.render();
        });
    }

    @Subscribe public void onPluginMessage(PluginMessage event) {
        Session session = active;
        if (session != null) session.markers.onPluginMessage(event);
    }

    @Override protected void shutDown() {
        Session session = active;
        active = null;
        toolbar.removeNavigation(session.nav);
        overlays.remove(session.hud);
        overlays.remove(session.markers);
        overlays.remove(session.markers.minimap);
        clientThread.invokeLater(() -> session.markers.update(null));
    }

    @Subscribe public void onProfileChanged(ProfileChanged event) {
        Session session = active;
        if (session == null) return;
        SwingUtilities.invokeLater(() -> {
            if (session != active) return;
            DisplaySettings settings = readDisplay();
            session.panel.setDisplay(settings);
            session.applyDisplay(settings);
        });
    }

    private DisplaySettings readDisplay() {
        return DisplaySettings.read(config.getConfiguration(GROUP, "hidden"),
            config.getConfiguration(GROUP, "textOnly"), config.getConfiguration(GROUP, "overlayFontSize"),
            config.getConfiguration(GROUP, "glassTheme"));
    }

    // Let Quest Helper resolve its conditions for this tick before reading the active step.
    @Subscribe(priority = -1) public void onGameTick(GameTick tick) {
        Session session = active;
        if (session != null && client.getGameState() == GameState.LOGGED_IN) session.tick();
    }

    @Subscribe public void onGameStateChanged(GameStateChanged event) {
        Session session = active;
        if (session == null || event.getGameState() == GameState.LOGGED_IN) return;
        session.hud.update(null, false);
        session.markers.update(null);
        // A scene load can occur during a fall. Preserve the failed obstacle until the player climbs out.
        if (event.getGameState() != GameState.LOADING) session.disconnect();
    }

    private final class Session {
        private final GuideOverlay hud = new GuideOverlay(PrifGuidePlugin.this, items::getImage);
        private final Markers markers = new Markers(PrifGuidePlugin.this, client, map, events, outlines);
        private final GuidePanel panel;
        private final NavigationButton nav;

        // Owned by the client thread after startup.
        private DisplaySettings display;
        private CharacterProgress progress;
        private Plugin questHelper;
        private QuestHelperBridge bridge;
        private Quest checkedQuest;
        private boolean checkedFinished;
        private boolean warned;

        Session() {
            display = readDisplay();
            panel = new GuidePanel(display, this::edit, this::saveDisplay, this::toggleQuest);
            nav = NavigationButton.builder().tooltip("Prif Guide").icon(Art.icon()).priority(6).panel(panel).build();
        }

        private void saveDisplay(DisplaySettings settings) {
            if (active != this) return;
            config.setConfiguration(GROUP, "hidden", Display.hidden(settings.visible));
            config.setConfiguration(GROUP, "textOnly", settings.style.textOnly);
            config.setConfiguration(GROUP, "overlayFontSize", settings.style.fontSize);
            config.setConfiguration(GROUP, "glassTheme", settings.style.theme.name());
            applyDisplay(settings);
        }

        private void applyDisplay(DisplaySettings settings) {
            clientThread.invokeLater(() -> {
                if (active != this) return;
                display = settings;
                render();
            });
        }

        private boolean current(String key) {
            return active == this && progress != null && key != null && key.equals(progress.profile)
                && key.equals(config.getRSProfileKey());
        }

        private void toggleQuest(String key, Step selected, String activeQuest) {
            clientThread.invokeLater(() -> {
                if (!current(key) || questHelper == null || client.getGameState() != GameState.LOGGED_IN) return;
                if (activeQuest != null) {
                    try {
                        QuestHelperBridge.stop(questHelper, activeQuest);
                    } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                        LOG.warn("Cannot stop the helper for {}", activeQuest, ex);
                    }
                } else if (progress.journey.selected() == selected && selected.quest != null) {
                    startQuest(selected.quest, false);
                    progress.save();
                }
                render();
            });
        }

        private void edit(String key, Consumer<Journey> change, boolean selecting) {
            clientThread.invokeLater(() -> {
                if (!current(key)) return;
                Journey journey = progress.journey;
                Step previous = journey.selected();
                change.accept(journey);
                Step selected = journey.selected();
                if ((selecting || previous != selected) && selected.quest != null
                    && client.getGameState() == GameState.LOGGED_IN) {
                    startQuest(selected.quest, true);
                }
                progress.save();
                // A newly selected step needs a fresh snapshot of its own inventory or arena counters.
                if (previous != selected && !selected.counters.isEmpty()
                    && client.getGameState() == GameState.LOGGED_IN) tick();
                else render();
            });
        }

        private void tick() {
            Player local = client.getLocalPlayer();
            String key = config.getRSProfileKey();
            ItemContainer inv = client.getItemContainer(InventoryID.INV);
            if (local == null || key == null || inv == null) return;
            if (progress == null || !key.equals(progress.profile)) {
                progress = new CharacterProgress(config, key);
                bridge = new QuestHelperBridge(client);
                checkedQuest = null;
            }
            Facts facts = RuneLiteReader.read(client, local.getWorldLocation(), inv);
            progress.journey.observe(facts);
            progress.journey.checkQuests(this::finished);
            RuneLiteReader.readCounters(client, inv, progress.journey.selected(), facts);
            progress.save();
            render();
        }

        private boolean finished(Quest quest) {
            boolean complete = quest.getState(client) == QuestState.FINISHED;
            if (quest == progress.journey.selected().quest) {
                checkedQuest = quest;
                checkedFinished = complete;
            }
            return complete;
        }

        private void startQuest(Quest quest, boolean allowSwitch) {
            if (progress.journey.checkQuest(quest, this::finished)) return;
            if (questHelper == null) return;
            try {
                if (!QuestHelperBridge.start(questHelper, quest, allowSwitch))
                    LOG.debug("Quest Helper did not start {}", quest.getName());
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                LOG.warn("Cannot start the helper for {}", quest.getName(), ex);
            }
        }

        private QuestGuidance readQuest() {
            try {
                return bridge.read(questHelper, display.visible.contains(Display.QUEST_ITEMS));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                if (!warned) LOG.warn("Cannot read Quest Helper. Using walkthrough guidance.", ex);
                warned = true;
                return null;
            }
        }

        // A checkbox can be overridden or refer to a side objective. Reuse the journal
        // read from tracking, and refresh once when returning to an untracked quest.
        private View.HelperStatus helperStatus(QuestGuidance activeQuest) {
            Quest selected = progress.journey.selected().quest;
            if (questHelper == null || activeQuest != null || selected == null) {
                checkedQuest = null;
                return questHelper == null ? View.HelperStatus.UNAVAILABLE : View.HelperStatus.READY;
            }
            if (checkedQuest != selected) finished(selected);
            return checkedFinished ? View.HelperStatus.FINISHED : View.HelperStatus.READY;
        }

        private void render() {
            if (progress == null || client.getGameState() != GameState.LOGGED_IN) return;
            QuestGuidance quest = readQuest();
            View view = new View(progress.journey, display, quest, client.getTopLevelWorldView(), helperStatus(quest));
            markers.update(view, quest == null ? null : quest.entity);
            hud.update(view, panel.showsInstruction());
            publish(progress.profile, view);
        }

        private void disconnect() {
            if (progress == null) return;
            progress = null;
            bridge = null;
            publish(null, null);
        }

        private void publish(String key, View view) {
            SwingUtilities.invokeLater(() -> {
                if (active != this) return;
                panel.showView(key, view);
            });
        }
    }
}
