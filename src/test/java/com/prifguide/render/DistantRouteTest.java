package com.prifguide.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DistantRouteTest {
    private final WorldPoint start = new WorldPoint(3200, 3200, 0);
    private final WorldPoint goal = start.dx(300);
    private final EventBus events = new EventBus();
    private final List<PluginMessage> queries = new ArrayList<>();
    private final DistantRoute route = new DistantRoute(events);

    DistantRouteTest() {
        events.register(PluginMessage.class, queries::add, 0);
    }

    private PluginMessage result(int index, List<WorldPoint> path, List<?> transports) {
        Map<String, Object> query = queries.get(index).getData();
        return new PluginMessage("shortestpath", "result", Map.of(
            "id", query.get("id"), "start", query.get("start"), "target", query.get("target"),
            "reached", true, "path", path, "transports", transports));
    }

    @Test void silentQueryReusesTheFirstWalkingLegAndStopsBeforeTransport() {
        assertTrue(route.walkingLeg(start, goal, 1).isEmpty());
        PluginMessage query = queries.get(0);
        assertEquals("shortestpath", query.getNamespace());
        assertEquals("query", query.getName());
        assertEquals(start, query.getData().get("start"));
        assertEquals(goal, query.getData().get("target"));
        WorldPoint gate = start.dy(2);
        route.accept(result(0, List.of(start, start.dy(1), gate, gate.dx(1), gate.dx(2)),
            List.of(Map.of("origin", gate, "destination", gate.dx(1)))));
        assertEquals(List.of(start.dy(1), gate), route.walkingLeg(start.dy(1), goal, 20));
        assertEquals(List.of(gate), route.walkingLeg(gate, goal, 21));
        assertEquals(1, queries.size());
        assertTrue(route.walkingLeg(gate.dx(1), goal, 22).isEmpty());
        assertEquals(2, queries.size());
        assertEquals(gate.dx(1), queries.get(1).getData().get("start"));
    }

    @Test void ignoresStaleRepliesAndStopsAtDiscontinuousSteps() {
        route.walkingLeg(start, goal, 1);
        route.walkingLeg(start, goal.dy(10), 2);
        route.accept(result(0, List.of(start, start.dx(1)), List.of()));
        assertTrue(route.walkingLeg(start, goal.dy(10), 3).isEmpty());
        route.accept(result(1, List.of(start, start.dy(1), goal), List.of()));
        assertEquals(List.of(start.dy(1)), route.walkingLeg(start, goal.dy(10), 4));

        route.walkingLeg(start, goal, 5);
        route.clear();
        route.accept(result(2, List.of(start, start.dx(1)), List.of()));
        assertTrue(route.walkingLeg(start, goal, 6).isEmpty());
    }

    @Test void noReplyDoesNotCauseAQueryEveryTick() {
        for (int tick = 0; tick < 10; tick++)
            assertTrue(route.walkingLeg(start, goal, tick).isEmpty());
        assertEquals(1, queries.size());
        assertTrue(route.walkingLeg(start, goal, 10).isEmpty());
        assertEquals(2, queries.size());
    }
}
