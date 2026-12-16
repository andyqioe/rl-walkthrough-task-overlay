package com.prifguide.render;

import com.prifguide.render.ui.CardRow;
import com.prifguide.render.ui.GlassTheme;
import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.route.Journey;
import com.prifguide.route.Route;
import com.prifguide.route.TestPlayer;
import java.awt.image.BufferedImage;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuideCardTest {
    @Test void compactThemesRetainDirectionsAndExactBalancesInTheSidebar() {
        GuideCard hud = GuideCard.hud(), side = GuideCard.sidebar();
        Journey j = TestPlayer.arenaJourney();
        for (GlassTheme theme : GlassTheme.values()) {
            OverlayStyle style = OverlayStyle.DEFAULT.withTheme(theme);
            View view = new View(j, new DisplaySettings(DisplaySettings.DEFAULT.visible, style));
            List<CardRow> shown = hud.rows(view, style, true);
            assertTrue(side.rows(view, style, false).containsAll(view.meters));
            BufferedImage compact = hud.render(view, true);
            assertSame(compact, hud.render(view, true));
            if (theme == GlassTheme.TIDE) {
                assertTrue(shown.containsAll(view.meters));
                assertSame(compact, hud.render(view, false));
            } else {
                assertTrue(compact.getHeight() < hud.render(view, false).getHeight());
                assertTrue(shown.contains(CardRow.BREAK));
                if (theme == GlassTheme.PEARL) {
                    for (CardRow.Meter m : view.meters) assertEquals(m.fraction < 1, shown.contains(m));
                } else {
                    assertTrue(shown.stream().anyMatch(CardRow.Rings.class::isInstance));
                    assertTrue(shown.contains(view.meters.get(0)));
                }
            }
            List<CardRow> plain = hud.rows(view, style.withTextOnly(true), true);
            assertTrue(plain.containsAll(view.meters));
            assertFalse(plain.contains(CardRow.BREAK));
        }
    }

    @Test void unknownArenaReadingsRemainDistinctFromZeroAndRespectVisibility() {
        Journey j = TestPlayer.arenaJourney();
        j.facts().readings.clear();
        GuideCard hud = GuideCard.hud();
        for (GlassTheme theme : GlassTheme.values()) {
            OverlayStyle style = OverlayStyle.DEFAULT.withTheme(theme);
            View missing = new View(j, new DisplaySettings(EnumSet.of(Display.HUD, Display.POINTS), style));
            assertEquals(4, missing.meters.size());
            assertTrue(missing.meters.stream().noneMatch(m -> m.known));
            BufferedImage empty = hud.render(missing);
            j.facts().readings.put(j.selected().counters.get(0), 0);
            View zero = new View(j, new DisplaySettings(missing.show, style));
            assertTrue(zero.meters.get(0).known);
            assertNotSame(empty, hud.render(zero));
            j.facts().readings.clear();
            View hidden = new View(j, new DisplaySettings(EnumSet.of(Display.HUD), style));
            assertTrue(hidden.meters.isEmpty());
            assertTrue(hud.render(hidden).getHeight() < empty.getHeight());
        }
    }

    @Test void overlayStylePreservesNumbersAndLeavesSidebarIntact() {
        Journey journey = new Journey();
        journey.select(Route.lookup("mtaSpell"));
        journey.observe(TestPlayer.facts(3364, 3318));
        GuideCard hud = GuideCard.hud(), sidebar = GuideCard.sidebar();
        View initial = new View(journey, DisplaySettings.DEFAULT);
        BufferedImage original = hud.render(initial), side = sidebar.render(initial);
        assertNotEquals(0, original.getRGB(132, 5));
        for (int size = 11; size <= 20; size++) {
            View plain = new View(journey, new DisplaySettings(initial.show, new OverlayStyle(true, size)));
            assertEquals(initial.meters, plain.meters);
            assertSame(side, sidebar.render(plain));
            BufferedImage text = hud.render(plain);
            assertSame(text, hud.render(plain));
            assertEquals(0, text.getRGB(132, 5));
        }
        assertNotEquals(0, hud.render(initial).getRGB(132, 5));
    }

    @Test void hiddenHudAndLogoutClearOnlyTheAffectedImages() {
        Journey journey = new Journey();
        journey.select(Route.lookup("mtaSpell"));
        journey.observe(TestPlayer.facts(3364, 3318));
        EnumSet<Display> show = EnumSet.allOf(Display.class);
        View enabled = new View(journey, show);
        GuideCard sidebar = GuideCard.sidebar();
        GuideCard hud = GuideCard.hud();
        BufferedImage side = sidebar.render(enabled);
        BufferedImage game = hud.render(enabled);
        assertEquals(213, side.getWidth());
        assertEquals(264, game.getWidth());
        show.remove(Display.HUD);
        View hidden = new View(journey, show);
        assertNull(hud.render(hidden));
        assertSame(side, sidebar.render(hidden));
        assertNotSame(game, hud.render(enabled));
        assertNull(sidebar.render(null));
        assertNull(hud.render(null));
        assertNotSame(side, sidebar.render(enabled));
    }
}
