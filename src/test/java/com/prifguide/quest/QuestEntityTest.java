package com.prifguide.quest;

import com.prifguide.PrifGuidePlugin;
import com.prifguide.data.Waypoint;
import com.prifguide.render.Display;
import com.prifguide.render.DisplaySettings;
import com.prifguide.render.Markers;
import com.prifguide.render.View;
import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.route.Journey;
import com.prifguide.route.TestPlayer;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.TileObject;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestEntityTest {
    private static final Waypoint ANCHOR = Waypoint.at("Bazaar", 1686, 3109, 0);
    private static final WorldPoint LIVE = new WorldPoint(3202, 3201, 0);
    // Any template lookup or ground projection in this instance fails the test.
    private final WorldView world = stub(WorldView.class, Map.of("getPlane", 0, "isInstance", true));
    private final Player player = stub(Player.class, Map.of("getWorldView", world));
    private final Client client = stub(Client.class, Map.of("getTopLevelWorldView", world, "getLocalPlayer", player));
    private final Markers markers = new Markers(new PrifGuidePlugin(), client, null);

    @Test void labelFollowsTheMovingModelBetweenTicksAndLeavesRoomForTheNativeArrow() {
        Rectangle hull = new Rectangle(60, 140, 30, 80);
        NPC npc = stub(NPC.class, Map.of("getId", 12929, "getConvexHull", hull));
        update(new QuestEntity(npc, null, LIVE, new Helper()), Display.TILE, Display.HIGHLIGHT, Display.LABEL);
        BufferedImage first = render();
        assertNotEquals(0, first.getRGB(75, 78));
        assertEquals(0, first.getRGB(75, 120), "Keep the arrow visible");
        assertEquals(0, first.getRGB(75, 160), "Keep the native outline");
        hull.translate(120, 0);
        BufferedImage moved = render();
        assertEquals(0, moved.getRGB(75, 78));
        assertNotEquals(0, moved.getRGB(195, 78));
        markers.update(null);
        assertEquals(0, render().getRGB(195, 78));
    }

    @Test void ownHighlightFollowsTheNpcOrObjectAndRespectsTheDisplaySwitch() {
        NPC npc = stub(NPC.class, Map.of("getId", 12929, "getConvexHull", new Rectangle(40, 100, 30, 70)));
        TileObject object = stub(TileObject.class, Map.of("getClickbox", new Rectangle(120, 100, 60, 50)));
        QuestEntity crate = new QuestEntity(null, object, LIVE, null);
        update(new QuestEntity(npc, null, LIVE, null), Display.HIGHLIGHT);
        assertNotEquals(0, render().getRGB(50, 115));
        update(crate, Display.TILE, Display.HIGHLIGHT);
        BufferedImage next = render();
        assertEquals(0, next.getRGB(50, 115));
        assertNotEquals(0, next.getRGB(150, 115));
        update(crate, Display.TILE);
        assertEquals(0, render().getRGB(150, 115));
    }

    private void update(QuestEntity entity, Display first, Display... rest) {
        Journey journey = new Journey();
        journey.observe(TestPlayer.facts(3201, 3201));
        DisplaySettings settings = new DisplaySettings(EnumSet.of(first, rest), OverlayStyle.DEFAULT);
        QuestGuidance quest = new QuestGuidance("Quest", "Action", ANCHOR, entity, List.of());
        markers.update(new View(journey, settings, quest, world), entity);
    }

    private BufferedImage render() {
        BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try { markers.render(g); } finally { g.dispose(); }
        return image;
    }

    public static class Helper {
        public enum Style { OUTLINE }
        public Helper getConfig() { return this; }
        public Style highlightStyleNpcs() { return Style.OUTLINE; }
        public boolean showMiniMapArrow() { return true; }
    }

    private static <T> T stub(Class<T> type, Map<String, Object> values) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            if (!values.containsKey(method.getName())) throw new AssertionError(method);
            return values.get(method.getName());
        }));
    }
}
