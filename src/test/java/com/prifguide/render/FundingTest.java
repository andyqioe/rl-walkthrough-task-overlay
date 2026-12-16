package com.prifguide.render;

import com.prifguide.data.PyramidSites;
import com.prifguide.route.Facts;
import com.prifguide.route.Journey;
import com.prifguide.route.JourneyTest;
import com.prifguide.route.Route;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class FundingTest {
    @ParameterizedTest
    @ValueSource(strings = {"travel", "laps"})
    void keepTheRebuildMeterUntilLeavingCamp(String id) {
        Journey j = new Journey();
        j.select(Route.lookup(id));
        Facts f = JourneyTest.facts(3344, 2828);
        f.coins = 140_000;
        f.tops = 1;
        j.observe(f);
        assertSame(PyramidSites.SIMON, j.guidance().waypoint);
        f.coins += 10_000;
        f.tops = 0;
        j.observe(f);
        View view = new View(f, j, j.guidance(), Set.of(Display.GP));
        assertSame(PyramidSites.INNER_ENTRY, view.step.waypoint);
        assertEquals(150.0 / 160, view.meters.get(0).fraction);
        f.coins += 10_000;
        j.observe(f);
        assertSame(PyramidSites.OUTER_EXIT, j.guidance().waypoint);
        f.point = new WorldPoint(3090, 3475, 0);
        f.coins = 150_000;
        j.observe(f);
        view = new View(f, j, j.guidance(), Set.of(Display.GP));
        assertEquals("Edgeville lever", view.step.waypoint.label);
        assertEquals(1, view.meters.get(0).fraction);
    }
}
