package com.prifguide.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;

/** Ask Shortest Path for directions without changing its own displayed route. Client thread only. */
final class DistantRoute {
    private static final int RETRY_TICKS = 10;
    private static final int REROUTE_TILES = 8;
    private final EventBus events;
    private WorldPoint origin, destination, landing;
    private String pending;
    private int sentTick;
    private List<WorldPoint> leg = List.of();

    DistantRoute(EventBus events) {
        this.events = events;
    }

    void clear() {
        destination = null;
        landing = null;
        pending = null;
        leg = List.of();
    }

    List<WorldPoint> walkingLeg(WorldPoint start, WorldPoint goal, int tick) {
        if (events == null) return List.of();
        if (goal.equals(destination) && !start.equals(landing)) {
            int index = leg.indexOf(start);
            if (index >= 0) {
                // Discard tiles behind the player, including doors that may have closed again.
                if (index > 0) leg = leg.subList(index, leg.size());
                return leg;
            }
            // Avoid a new search on every tick if the plugin is absent or the player steps aside.
            if (start.distanceTo(origin) <= REROUTE_TILES && (!leg.isEmpty() || tick - sentTick < RETRY_TICKS))
                return leg;
        }
        clear();
        origin = start;
        destination = goal;
        sentTick = tick;
        pending = "prifguide-" + UUID.randomUUID();
        events.post(new PluginMessage("shortestpath", "query",
            Map.of("id", pending, "start", start, "target", goal)));
        return leg;
    }

    void accept(PluginMessage message) {
        if (pending == null || !"shortestpath".equals(message.getNamespace()) || !"result".equals(message.getName()))
            return;
        Map<String, Object> data = message.getData();
        if (data == null || !pending.equals(data.get("id"))) return;
        pending = null;
        if (!Boolean.TRUE.equals(data.get("reached")) || !origin.equals(data.get("start"))
            || !destination.equals(data.get("target")) || !(data.get("path") instanceof List)) return;

        // Do not connect the two ends of a teleport, boat, ladder or other transport with dots.
        Object stop = null;
        if (data.get("transports") instanceof List) {
            List<?> transports = (List<?>) data.get("transports");
            if (!transports.isEmpty() && transports.get(0) instanceof Map) {
                Map<?, ?> transport = (Map<?, ?>) transports.get(0);
                stop = transport.get("origin");
                if (transport.get("destination") instanceof WorldPoint)
                    landing = (WorldPoint) transport.get("destination");
            }
        }
        List<WorldPoint> steps = new ArrayList<>();
        WorldPoint previous = origin;
        for (Object value : (List<?>) data.get("path")) {
            if (!(value instanceof WorldPoint) || previous.equals(stop)) break;
            WorldPoint next = (WorldPoint) value;
            if (previous.distanceTo(next) > 1) break;
            if (!previous.equals(next)) steps.add(next);
            previous = next;
        }
        leg = steps;
    }
}
