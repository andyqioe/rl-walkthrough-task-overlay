package com.prifguide;

import com.prifguide.render.Art;
import com.prifguide.render.Display;
import com.prifguide.render.GuideOverlay;
import com.prifguide.render.GuidePanel;
import com.prifguide.render.Markers;
import com.prifguide.render.View;
import com.prifguide.route.Journey;
import java.util.Set;
import java.util.function.Consumer;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;

@PluginDescriptor(name = "Prif Guide - Wilderness Agility",
    description = "A UIM checklist, waypoints and progress for the Wilderness Agility chapter",
    tags = {"uim", "agility", "guide", "prifddinas", "wilderness"})
public final class PrifGuidePlugin extends Plugin {
    private static final String GROUP = "prifguide";
    @Inject private Client client;
    @Inject private ClientThread clientThread;
    @Inject private ClientToolbar toolbar;
    @Inject private OverlayManager overlays;
    @Inject private WorldMapPointManager map;
    @Inject private ConfigManager config;

    // Lifecycle changes run on Swing. Client callbacks keep the activation that scheduled them.
    private volatile Session active;

    @Override protected void startUp() {
        Session session = new Session();
        active = session;
        overlays.add(session.hud);
        overlays.add(session.markers);
        overlays.add(session.markers.minimap);
        toolbar.addNavigation(session.nav);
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
            Set<Display> settings = readDisplay();
            session.panel.setVisibility(settings);
            session.applyDisplay(settings);
        });
    }

    private Set<Display> readDisplay() {
        return Set.copyOf(Display.read(config.getConfiguration(GROUP, "hidden")));
    }

    @Subscribe public void onGameTick(GameTick tick) {
        Session session = active;
        if (session != null && client.getGameState() == GameState.LOGGED_IN) session.tick();
    }

    @Subscribe public void onGameStateChanged(GameStateChanged event) {
        Session session = active;
        if (session == null || event.getGameState() == GameState.LOGGED_IN) return;
        session.hud.update(null);
        session.markers.update(null);
        // A scene load can occur during a fall. Preserve the failed obstacle until the player climbs out.
        if (event.getGameState() != GameState.LOADING) session.disconnect();
    }

    private final class Session {
        private final GuideOverlay hud = new GuideOverlay(PrifGuidePlugin.this);
        private final Markers markers = new Markers(PrifGuidePlugin.this, client, map);
        private final GuidePanel panel;
        private final NavigationButton nav;

        // Owned by the client thread after startup.
        private Set<Display> visible;
        private Journey journey;
        private String profile, saved;

        Session() {
            visible = readDisplay();
            panel = new GuidePanel(visible, this::edit, this::display);
            nav = NavigationButton.builder().tooltip("Prif Guide").icon(Art.icon()).priority(6).panel(panel).build();
        }

        private void display(Set<Display> show) {
            if (active != this) return;
            config.setConfiguration(GROUP, "hidden", Display.hidden(show));
            applyDisplay(show);
        }

        private void applyDisplay(Set<Display> settings) {
            clientThread.invokeLater(() -> {
                if (active != this) return;
                visible = settings;
                render();
            });
        }

        private void edit(String key, Consumer<Journey> change) {
            if (key == null) return;
            clientThread.invokeLater(() -> {
                if (active != this || !key.equals(profile) || !key.equals(config.getRSProfileKey())) return;
                change.accept(journey);
                save();
                render();
            });
        }

        private void tick() {
            Player local = client.getLocalPlayer();
            String key = config.getRSProfileKey();
            ItemContainer inv = client.getItemContainer(InventoryID.INV);
            if (local == null || key == null || inv == null) return;
            if (!key.equals(profile)) {
                profile = key;
                saved = config.getConfiguration(GROUP, key, "journey");
                journey = Journey.load(saved);
            }
            journey.observe(RuneLiteReader.read(client, local.getWorldLocation(), inv));
            save();
            render();
        }

        private void save() {
            String value = journey.encode();
            if (value.equals(saved)) return;
            config.setConfiguration(GROUP, profile, "journey", value);
            saved = value;
        }

        private void render() {
            if (profile == null || client.getGameState() != GameState.LOGGED_IN) return;
            View view = new View(journey.facts(), journey, journey.guidance(), visible);
            markers.update(view);
            hud.update(view);
            publish(profile, view);
        }

        private void disconnect() {
            if (profile == null) return;
            profile = null;
            journey = null;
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
