package com.prifguide.render;

import com.prifguide.data.Waypoint;
import com.prifguide.render.ui.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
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
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.worldmap.WorldMapPoint;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;

public final class Markers extends Overlay {
    private final Client client;
    private final WorldMapPointManager map;
    private final WalkPath pathfinder = new WalkPath();
    private WorldMapPoint pin;
    private View view;
    private List<WorldPoint> trail = List.of();
    private TileObject object;
    private NPC npc;
    public final Overlay minimap;

    public Markers(Plugin plugin, Client client, WorldMapPointManager map) {
        super(plugin);
        this.client = client;
        this.map = map;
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

    public void update(View v) {
        view = v;
        object = null;
        npc = null;
        trail = List.of();
        Waypoint waypoint = v == null ? null : v.step.waypoint;
        if (pin != null && (waypoint == null || !v.show.contains(Display.MAP)
            || !pin.getWorldPoint().equals(waypoint.tile) || !pin.getTooltip().equals(waypoint.label))) {
            map.remove(pin);
            pin = null;
        }
        if (waypoint == null) return;
        WorldPoint target = waypoint.tile;
        if (pin == null && v.show.contains(Display.MAP)) {
            pin = new WorldMapPoint(target, Art.icon());
            pin.setName("Prif Guide");
            pin.setTooltip(waypoint.label);
            pin.setSnapToEdge(true);
            map.add(pin);
        }
        boolean highlight = v.show.contains(Display.HIGHLIGHT) && (waypoint.hasNpcs() || !waypoint.objects.isEmpty())
            && target.distanceTo(v.facts.point) < 60;
        boolean walk = !waypoint.offshore && v.show.contains(Display.PATH);
        if ((!highlight && !walk) || !active()) return;
        WorldView world = client.getTopLevelWorldView();
        if (walk) {
            trail = pathDots(pathfinder.find(world, v.facts.point, target), target, v.show.contains(Display.TILE));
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
        if (!waypoint.objects.isEmpty()) object = findObject(world, waypoint);
    }

    static List<WorldPoint> pathDots(List<WorldPoint> path, WorldPoint target, boolean showTile) {
        int last = path.size() - 1;
        return showTile && last >= 0 && target.equals(path.get(last)) ? path.subList(0, last) : path;
    }

    private boolean active() {
        if (view == null || view.step.waypoint == null) return false;
        WorldView world = client.getTopLevelWorldView();
        return world != null && !world.isInstance() && world.getPlane() == view.step.waypoint.tile.getPlane()
            && client.getLocalPlayer() != null && client.getLocalPlayer().getWorldView() == world;
    }

    private static TileObject findObject(WorldView world, Waypoint waypoint) {
        Tile[][] tiles = world.getScene().getTiles()[world.getPlane()];
        int cx = waypoint.tile.getX() - world.getBaseX(), cy = waypoint.tile.getY() - world.getBaseY();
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

    private Shape hull() {
        if (npc != null) return npc.getConvexHull();
        if (object instanceof GameObject) return ((GameObject) object).getConvexHull();
        if (object instanceof WallObject) return ((WallObject) object).getConvexHull();
        if (object instanceof GroundObject) return ((GroundObject) object).getConvexHull();
        if (object instanceof DecorativeObject) return ((DecorativeObject) object).getConvexHull();
        return null;
    }

    @Override public Dimension render(Graphics2D graphics) {
        if (view == null || (trail.isEmpty() && npc == null && object == null
            && !view.show.contains(Display.TILE) && !view.show.contains(Display.LABEL)) || !active()) return null;
        WorldView world = client.getTopLevelWorldView();
        LocalPoint local = LocalPoint.fromWorld(world, view.step.waypoint.tile);
        if (local == null) return null;
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Theme.prepare(g);
            g.setStroke(new BasicStroke(2f));
            for (WorldPoint tile : trail) {
                LocalPoint loc = LocalPoint.fromWorld(world, tile);
                if (loc == null) continue;
                Point dot = Perspective.localToCanvas(client, loc, world.getPlane());
                if (dot != null) {
                    g.setColor(Theme.INK);
                    g.fillOval(dot.getX() - 4, dot.getY() - 4, 8, 8);
                    g.setColor(Theme.MINT);
                    g.fillOval(dot.getX() - 3, dot.getY() - 3, 6, 6);
                }
            }
            if (view.show.contains(Display.TILE)) {
                Polygon poly = Perspective.getCanvasTilePoly(client, local);
                if (poly != null) {
                    g.setColor(new Color(97, 227, 197, 51));
                    g.fill(poly);
                    g.setColor(Theme.MINT);
                    g.draw(poly);
                }
            }
            Shape hull = hull();
            if (hull != null) {
                g.setColor(new Color(255, 203, 114, 45));
                g.fill(hull);
                g.setColor(Theme.GOLD);
                g.draw(hull);
            }
            if (view.show.contains(Display.LABEL)) {
                Point p = Perspective.localToCanvas(client, local, world.getPlane(), 55);
                if (p != null) {
                    g.setFont(Theme.SMALL);
                    int w = g.getFontMetrics().stringWidth(view.step.waypoint.label);
                    g.setColor(Theme.INK);
                    g.fillRoundRect(p.getX() - w / 2 - 6, p.getY() - 15, w + 12, 21, 8, 8);
                    g.setColor(Theme.MINT);
                    g.drawString(view.step.waypoint.label, p.getX() - w / 2, p.getY());
                }
            }
        } finally { g.dispose(); }
        return null;
    }

    static double pointerScale(double tiles, double zoom) {
        // Keep distant arrows 52 pixels from the player at any minimap zoom.
        return Math.min(1.0, 52.0 / (tiles * zoom));
    }

    private void drawPointer(Graphics2D graphics) {
        WorldPoint p = client.getLocalPlayer().getWorldLocation(), t = view.step.waypoint.tile;
        int dx = t.getX() - p.getX(), dy = t.getY() - p.getY();
        double distance = Math.hypot(dx, dy);
        if (distance < 1) return;
        double scale = pointerScale(distance, client.getMinimapZoom());
        double units = Perspective.LOCAL_TILE_SIZE * scale;
        LocalPoint origin = client.getLocalPlayer().getLocalLocation();
        LocalPoint dest = origin.plus((int) Math.round(dx * units), (int) Math.round(dy * units));
        Point a = Perspective.localToMinimap(client, origin);
        Point b = Perspective.localToMinimap(client, dest);
        if (a == null || b == null) return;
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Theme.prepare(g);
            g.translate(b.getX(), b.getY());
            g.rotate(Math.atan2(b.getY() - a.getY(), b.getX() - a.getX()));
            Shape marker = scale == 1.0 ? new java.awt.geom.Ellipse2D.Float(-4, -4, 8, 8)
                : new Polygon(new int[]{7, -6, -3, -6}, new int[]{0, 6, 0, -6}, 4);
            g.setStroke(new BasicStroke(3));
            g.setColor(Theme.INK);
            g.draw(marker);
            g.setColor(Theme.MINT);
            g.fill(marker);
        } finally { g.dispose(); }
    }
}
