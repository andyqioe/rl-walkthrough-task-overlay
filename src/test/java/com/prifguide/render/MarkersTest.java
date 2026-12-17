package com.prifguide.render;

import com.prifguide.PrifGuidePlugin;
import com.prifguide.data.Waypoint;
import com.prifguide.quest.QuestGuidance;
import com.prifguide.render.ui.GlassTheme;
import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.route.Journey;
import com.prifguide.route.TestPlayer;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.CollisionData;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;
import org.junit.jupiter.api.Test;
import static java.util.Map.entry;
import static org.junit.jupiter.api.Assertions.*;

class MarkersTest {
    @Test void sceneLabelUsesOverlayThemeAndFontAndCanDropItsBackground() {
        String name = "Rewards Guardian";
        for (GlassTheme theme : GlassTheme.values()) {
            OverlayStyle style = OverlayStyle.DEFAULT.withTheme(theme).withFontSize(20);
            BufferedImage glass = Markers.labelImage(name, style);
            BufferedImage small = Markers.labelImage(name, style.withFontSize(11));
            assertTrue(small.getWidth() < glass.getWidth());
            assertTrue(small.getHeight() < glass.getHeight());
            int center = glass.getWidth() / 2;
            int opacity = glass.getRGB(center, 4) >>> 24;
            assertTrue(opacity > 0 && opacity < 255);
            assertEquals(theme.path.getRGB(), glass.getRGB(center, glass.getHeight() - 5));

            BufferedImage plain = Markers.labelImage(name, style.withTextOnly(true));
            assertTrue(plain.getHeight() < glass.getHeight());
            assertEquals(0, plain.getRGB(plain.getWidth() / 2, 0));
            assertTrue(contains(plain, theme.plainAccent.getRGB()));
        }
    }

    private static boolean contains(BufferedImage image, int rgb) {
        for (int y = 0; y < image.getHeight(); y++)
            for (int x = 0; x < image.getWidth(); x++)
                if (image.getRGB(x, y) == rgb) return true;
        return false;
    }

    @Test void minimapArrowStaysInBoundsAcrossZoomLevels() {
        for (double zoom : new double[]{2, 4, 8}) {
            assertEquals(52, 100 * zoom * Markers.pointerScale(100, zoom), 1e-9);
            assertEquals(1, Markers.pointerScale(5, zoom));
        }
    }

    @Test void skipPointersAtDestinationOrWithoutAUsableZoom() {
        assertEquals(0, Markers.pointerScale(0, 4));
        for (double zoom : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY})
            assertEquals(0, Markers.pointerScale(100, zoom));
    }

    @Test void adjacentPathIsVisibleUnlessTheTargetTileIsDrawn() {
        WorldPoint target = new WorldPoint(3000, 3900, 0);
        List<WorldPoint> path = List.of(target);
        assertEquals(path, Markers.pathDots(path, target, false));
        assertTrue(Markers.pathDots(path, target, true).isEmpty());
        assertEquals(path, Markers.pathDots(path, target.dx(1), true));
        assertTrue(Markers.pathDots(List.of(), target, true).isEmpty());
    }

    @Test void offSceneTargetStillDrawsTheLocalTrail() {
        // Flat, open scene with a north-facing camera and a destination well beyond the east edge.
        WorldView world = stub(WorldView.class, Map.of(
            "getId", 0, "getPlane", 0, "isInstance", false, "getBaseX", 3200, "getBaseY", 3200,
            "getSizeX", 16, "getSizeY", 16, "getTileSettings", new byte[4][16][16],
            "getTileHeights", new int[4][17][17], "getCollisionMaps", new CollisionData[]{() -> new int[16][16]}));
        Player player = stub(Player.class, Map.of("getWorldView", world));
        Client client = stub(Client.class, Map.ofEntries(
            entry("getTopLevelWorldView", world), entry("getWorldView", world), entry("getLocalPlayer", player),
            entry("getTickCount", 1), entry("isGpu", false),
            entry("getCameraX", 0), entry("getCameraY", 0), entry("getCameraZ", 0),
            entry("getCameraPitch", 0), entry("getCameraYaw", 0), entry("getScale", 64),
            entry("getViewportWidth", 256), entry("getViewportHeight", 256),
            entry("getViewportXOffset", 0), entry("getViewportYOffset", 0)));
        Journey journey = new Journey();
        journey.observe(TestPlayer.facts(3208, 3208));
        QuestGuidance quest = new QuestGuidance("Quest", "Walk east.", Waypoint.at("East", 3400, 3208, 0));
        assertNull(LocalPoint.fromWorld(world, quest.waypoint.tile));

        EventBus events = new EventBus();
        List<PluginMessage> queries = new ArrayList<>();
        events.register(PluginMessage.class, queries::add, 0);
        Markers markers = new Markers(new PrifGuidePlugin(), client, null, events);
        DisplaySettings display = new DisplaySettings(EnumSet.of(Display.PATH, Display.TILE, Display.LABEL),
            OverlayStyle.DEFAULT);
        for (DisplaySettings settings : List.of(display, display.toggle(Display.PATH))) {
            markers.update(new View(journey, settings, quest, world));
            BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            try { markers.render(g); } finally { g.dispose(); }
            assertEquals(settings.visible.contains(Display.PATH), contains(image, settings.style.theme.path.getRGB()));
        }
        assertEquals(1, queries.size());
        assertEquals(quest.waypoint.tile, queries.get(0).getData().get("target"));
    }

    private static <T> T stub(Class<T> type, Map<String, Object> returns) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            if (!returns.containsKey(method.getName())) throw new AssertionError(method);
            return returns.get(method.getName());
        }));
    }
}
