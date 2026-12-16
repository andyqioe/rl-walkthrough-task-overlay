package com.prifguide;

import com.prifguide.route.Facts;
import com.prifguide.route.Route;
import com.prifguide.route.Step;
import com.prifguide.route.TestPlayer;
import java.lang.reflect.Proxy;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.widgets.Widget;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CounterTest {
    private static Widget widget(String points, boolean hidden) {
        return (Widget) Proxy.newProxyInstance(Widget.class.getClassLoader(), new Class<?>[]{Widget.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "getText": return points;
                    case "isHidden": return hidden;
                    default: throw new AssertionError(method);
                }
            });
    }

    @Test void readTheVisibleRoomBeforeLobbyAndNeverInventMissingPoints() {
        Map<Integer, Widget> widgets = Map.of(12845062, widget("189", false), 36241421, widget("8", false),
            12976134, widget("77", true), 36241418, widget("<col=ff0000>230</col>", false),
            36241420, widget("3,500", false));
        Client client = (Client) Proxy.newProxyInstance(Client.class.getClassLoader(), new Class<?>[]{Client.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "getVarbitValue": assertEquals(1505, args[0]); return 1;
                    case "getWidget": return widgets.get(args[0]);
                    default: throw new AssertionError(method);
                }
            });
        Facts f = TestPlayer.facts(3363, 3318);
        Step step = Route.lookup("mtaReserve");
        RuneLiteReader.readCounters(client, null, step, f);
        assertTrue(f.peaches && f.insideRoom);
        assertEquals(230, f.readings.get(step.counters.get(0)));
        assertEquals(189, f.readings.get(step.counters.get(1)));
        assertEquals(3500, f.readings.get(step.counters.get(2)));
        assertNull(f.readings.get(step.counters.get(3)));
        assertNull(RuneLiteReader.pointValue("2/5"));
        assertNull(RuneLiteReader.pointValue(""));
        assertEquals(0, RuneLiteReader.pointValue("0"));
    }

    @Test void wandTotalsAreInclusiveAndOnlyReadRequestedStacks() {
        Map<Integer, Integer> amounts = Map.of(561, 4100, 564, 2000, 563, 1800);
        ItemContainer inv = (ItemContainer) Proxy.newProxyInstance(ItemContainer.class.getClassLoader(),
            new Class<?>[]{ItemContainer.class}, (proxy, method, args) -> {
                assertEquals("count", method.getName());
                return amounts.get(args[0]);
            });
        Facts f = new Facts();
        Step step = Route.lookup("mtaWandRunes");
        RuneLiteReader.readCounters(null, inv, step, f);
        assertEquals(3, f.readings.size());
        assertEquals(4100, f.readings.get(step.counters.get(0)));
        assertEquals(4200, step.counters.get(0).target(f));
        assertEquals(2000, step.counters.get(1).target(f));
        assertEquals(1800, step.counters.get(2).target(f));
    }
}
