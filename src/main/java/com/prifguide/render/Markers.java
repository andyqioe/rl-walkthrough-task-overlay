package com.prifguide.render;

import com.prifguide.data.Waypoint;
import com.prifguide.quest.QuestEntity;
import com.prifguide.render.ui.GlassTheme;
import com.prifguide.render.ui.Glyph;
import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.render.ui.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.DecorativeObject;
import net.runelite.api.GameObject;
import net.runelite.api.GroundObject;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.Tile;
import net.runelite.api.TileObject;
import net.runelite.api.WallObject;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;
import net.runelite.client.ui.overlay.worldmap.WorldMapPoint;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;

public final class Markers extends Overlay {
    private static final FontRenderContext LABEL_METRICS = new FontRenderContext(null, true, false);
    private static final Color HULL_FILL = new Color(255, 203, 114, 45);
    private final Client client;
    private final WorldMapPointManager map;
    private final ModelOutlineRenderer outlines;
    private final WalkPath pathfinder = new WalkPath();
    private final DistantRoute distant;
    private WorldMapPoint pin;
    private View view;
    private BufferedImage label;
    private List<WorldPoint> trail = List.of();
    private TileObject object;
    private NPC npc;
    private QuestEntity entity;
    public final Overlay minimap;

    public Markers(Plugin plugin, Client client, WorldMapPointManager map) {
        this(plugin, client, map, null);
    }

    public Markers(Plugin plugin, Client client, WorldMapPointManager map, EventBus events) {
        this(plugin, client, map, events, null);
    }

    public Markers(Plugin plugin, Client client, WorldMapPointManager map, EventBus events,
                   ModelOutlineRenderer outlines) {
        super(plugin);
        this.client = client;
        this.map = map;
        this.outlines = outlines;
        distant = new DistantRoute(events);
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.ABOVE_SCENE);
        minimap = new Overlay(plugin) {
            { setPosition(OverlayPosition.DYNAMIC); setLayer(OverlayLayer.ABOVE_WIDGETS); }
            @Override public String getName() { return "Prif Guide minimap"; }
            @Override public Dimension render(Graphics2D graphics) {
                if (active() && view.show.contains(Display.MINIMAP)) drawPointer(graphics);
                return null;
            }
        };
    }

    public void onPluginMessage(PluginMessage message) {
        distant.accept(message);
    }

    public void update(View v) {
        update(v, null);
    }

    public void update(View v, QuestEntity entity) {
        View previous = view;
        view = v;
        this.entity = entity;
        object = null;
        npc = null;
        trail = List.of();
        Waypoint waypoint = v == null ? null : v.waypoint;
        boolean walk = waypoint != null && !waypoint.offshore && v.show.contains(Display.PATH);
        if (!walk || v.sceneTarget == null || previous == null || !v.sceneTarget.equals(previous.sceneTarget))
            distant.clear();
        // The screen position changes each frame, but the pill only changes with its content or style.
        if (waypoint == null || v.sceneTarget == null || !v.show.contains(Display.LABEL)) label = null;
        else if (label == null || !v.style.equals(previous.style)
            || !waypoint.label.equals(previous.waypoint.label)) {
            label = labelImage(waypoint.label, v.style);
        }
        if (pin != null && (waypoint == null || !v.show.contains(Display.MAP)
            || !pin.getWorldPoint().equals(waypoint.tile) || !pin.getTooltip().equals(waypoint.label))) {
            map.remove(pin);
            pin = null;
        }
        if (waypoint == null) return;
        if (pin == null && v.show.contains(Display.MAP)) {
            pin = new WorldMapPoint(waypoint.tile, Art.icon());
            pin.setName("Prif Guide");
            pin.setTooltip(waypoint.label);
            pin.setSnapToEdge(true);
            map.add(pin);
        }
        WorldPoint target = v.sceneTarget;
        if (target == null) return;
        boolean highlight = v.show.contains(Display.HIGHLIGHT) && (waypoint.hasNpcs() || !waypoint.objects.isEmpty())
            && target.distanceTo(v.facts.point) < 60;
        if ((!highlight && !walk) || !active()) return;
        WorldView world = client.getTopLevelWorldView();
        if (walk) {
            List<WorldPoint> path = pathfinder.find(world, v.facts.point, target, () -> world.isInstance()
                ? List.of() : distant.walkingLeg(v.facts.point, target, client.getTickCount()));
            trail = pathDots(path, target, entity != null || v.show.contains(Display.TILE));
        }
        if (!highlight) return;
        if (waypoint.hasNpcs()) {
            for (NPC candidate : world.npcs()) {
                if (waypoint.matchesNpc(candidate.getId()) && candidate.getWorldLocation().distanceTo(target) <= 12) {
                    npc = candidate;
                    break;
                }
            }
        }
        if (!waypoint.objects.isEmpty()) object = findObject(world, waypoint, target);
    }

    static List<WorldPoint> pathDots(List<WorldPoint> path, WorldPoint target, boolean marked) {
        int last = path.size() - 1;
        return marked && last >= 0 && target.equals(path.get(last)) ? path.subList(0, last) : path;
    }

    private boolean active() {
        if (view == null || view.waypoint == null || view.sceneTarget == null) return false;
        WorldView world = client.getTopLevelWorldView();
        return world != null && (!world.isInstance() || view.followingQuest) && world.getPlane() == view.sceneTarget.getPlane()
            && client.getLocalPlayer() != null && client.getLocalPlayer().getWorldView() == world;
    }

    private static TileObject findObject(WorldView world, Waypoint waypoint, WorldPoint target) {
        Tile[][] tiles = world.getScene().getTiles()[world.getPlane()];
        int cx = target.getX() - world.getBaseX(), cy = target.getY() - world.getBaseY();
        // Search outward so the exit end of a pipe or a neighbouring wall cannot take priority.
        for (int radius = 0; radius <= 2; radius++) {
            for (int x = cx - radius; x <= cx + radius; x++) {
                for (int y = cy - radius; y <= cy + radius; y++) {
                    if (Math.max(Math.abs(x - cx), Math.abs(y - cy)) != radius) continue;
                    if (x < 0 || x >= tiles.length || y < 0 || y >= tiles[x].length) continue;
                    Tile t = tiles[x][y];
                    if (t == null) continue;
                    for (int id : waypoint.objects) {
                        for (TileObject o : t.getGameObjects()) if (o != null && o.getId() == id) return o;
                        if (t.getGroundObject() != null && t.getGroundObject().getId() == id) return t.getGroundObject();
                        if (t.getWallObject() != null && t.getWallObject().getId() == id) return t.getWallObject();
                        if (t.getDecorativeObject() != null && t.getDecorativeObject().getId() == id) return t.getDecorativeObject();
                    }
                }
            }
        }
        return null;
    }

    private static Shape hull(TileObject object) {
        if (object instanceof GameObject) return ((GameObject) object).getConvexHull();
        if (object instanceof WallObject) return ((WallObject) object).getConvexHull();
        if (object instanceof GroundObject) return ((GroundObject) object).getConvexHull();
        if (object instanceof DecorativeObject) return ((DecorativeObject) object).getConvexHull();
        return null;
    }

    @Override public Dimension render(Graphics2D graphics) {
        if (view == null || (trail.isEmpty() && npc == null && object == null && entity == null
            && !view.show.contains(Display.TILE) && label == null) || !active()) return null;
        WorldView world = client.getTopLevelWorldView();
        Graphics2D g = Theme.copy(graphics);
        try {
            GlassTheme theme = view.style.theme;
            g.setStroke(new BasicStroke(2f));
            for (WorldPoint tile : trail) {
                LocalPoint loc = LocalPoint.fromWorld(world, tile);
                if (loc == null) continue;
                Point dot = Perspective.localToCanvas(client, loc, world.getPlane());
                if (dot != null) {
                    g.setColor(Theme.INK);
                    g.fillOval(dot.getX() - 4, dot.getY() - 4, 8, 8);
                    g.setColor(theme.path);
                    g.fillOval(dot.getX() - 3, dot.getY() - 3, 6, 6);
                }
            }
            if (entity != null) {
                drawQuestEntity(g, theme);
                return null;
            }
            LocalPoint local = LocalPoint.fromWorld(world, view.sceneTarget);
            if (local == null) return null;
            if (view.show.contains(Display.TILE)) {
                Theme.highlight(g, Perspective.getCanvasTilePoly(client, local), theme.tileFill, theme.path);
            }
            Theme.highlight(g, npc != null ? npc.getConvexHull() : hull(object), HULL_FILL, Theme.GOLD);
            if (label != null) {
                Point p = Perspective.localToCanvas(client, local, world.getPlane(), 55);
                if (p != null) g.drawImage(label, p.getX() - label.getWidth() / 2, p.getY() - label.getHeight(), null);
            }
        } finally { g.dispose(); }
        return null;
    }

    private void drawQuestEntity(Graphics2D g, GlassTheme theme) {
        // Keep the native outline when enabled. Otherwise follow the same model ourselves.
        boolean highlight = view.show.contains(Display.HIGHLIGHT) && !entity.helperHighlights;
        if (!highlight && label == null) return;
        if (entity.npc != null && entity.npc.getId() < 0) return;
        if (highlight && outlines != null) {
            if (entity.npc != null) outlines.drawOutline(entity.npc, 3, theme.path, 2);
            else outlines.drawOutline(entity.object, 3, theme.path, 2);
        }
        if (label == null && outlines != null) return;
        Shape shape = entity.npc != null ? entity.npc.getConvexHull() : entity.object.getClickbox();
        if (shape == null && entity.object != null) shape = hull(entity.object);
        if (shape == null) return;
        if (highlight && outlines == null) Theme.highlight(g, shape, theme.tileFill, theme.path);
        if (label != null) {
            Rectangle2D bounds = shape.getBounds2D();
            int x = (int) bounds.getCenterX() - label.getWidth() / 2;
            int y = (int) bounds.getMinY() - label.getHeight() - (entity.helperArrow ? 44 : 6);
            g.drawImage(label, x, y, null);
        }
    }

    static BufferedImage labelImage(String text, OverlayStyle style) {
        GlassTheme theme = style.theme;
        Rectangle2D bounds = style.small.getStringBounds(text, LABEL_METRICS);
        int pad = style.textOnly ? 2 : 7;
        int x = style.textOnly ? 2 : 12;
        int icon = style.textOnly ? 0 : style.fontSize + 6;
        int width = (int) Math.ceil(bounds.getWidth()) + 2 * x + icon;
        int height = (int) Math.ceil(bounds.getHeight()) + 2 * pad;
        BufferedImage image = new BufferedImage(width, height + (style.textOnly ? 0 : 10), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            Theme.prepare(g);
            if (!style.textOnly) {
                theme.paint(g, 0, 0, width, height, height / 2);
                Glyph.PIN.draw(g, x, (height - style.fontSize) / 2, style.fontSize, theme.accent);
                int cx = width / 2, cy = height + 5;
                Polygon pin = new Polygon(new int[]{cx, cx + 4, cx, cx - 4}, new int[]{cy - 4, cy, cy + 4, cy}, 4);
                Theme.highlight(g, pin, theme.path, Color.WHITE);
            }
            g.setFont(style.small);
            g.setColor(style.textOnly ? theme.plainAccent : theme.text);
            Theme.drawText(g, text, x + icon, pad + g.getFontMetrics().getAscent(), style.textOnly);
        } finally { g.dispose(); }
        return image;
    }

    static double pointerScale(double tiles, double zoom) {
        if (tiles < 1 || zoom <= 0 || !Double.isFinite(zoom)) return 0;
        // Keep distant arrows 52 pixels from the player at any minimap zoom.
        return Math.min(1.0, 52.0 / (tiles * zoom));
    }

    private void drawPointer(Graphics2D graphics) {
        WorldPoint p = client.getLocalPlayer().getWorldLocation(), t = view.sceneTarget;
        int dx = t.getX() - p.getX(), dy = t.getY() - p.getY();
        double scale = pointerScale(Math.hypot(dx, dy), client.getMinimapZoom());
        if (scale == 0) return;
        double units = Perspective.LOCAL_TILE_SIZE * scale;
        LocalPoint origin = client.getLocalPlayer().getLocalLocation();
        LocalPoint dest = origin.plus((int) Math.round(dx * units), (int) Math.round(dy * units));
        Point a = Perspective.localToMinimap(client, origin);
        Point b = Perspective.localToMinimap(client, dest);
        if (a == null || b == null || a.equals(b)) return;
        Graphics2D g = Theme.copy(graphics);
        try {
            g.translate(b.getX(), b.getY());
            g.rotate(Math.atan2(b.getY() - a.getY(), b.getX() - a.getX()));
            Shape marker = scale == 1.0 ? new java.awt.geom.Ellipse2D.Float(-4, -4, 8, 8)
                : new Polygon(new int[]{7, -6, -3, -6}, new int[]{0, 6, 0, -6}, 4);
            g.setStroke(new BasicStroke(3));
            g.setColor(Theme.INK);
            g.draw(marker);
            g.setColor(view.style.theme.path);
            g.fill(marker);
        } finally { g.dispose(); }
    }
}
