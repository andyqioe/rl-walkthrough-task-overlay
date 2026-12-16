package com.prifguide.render;

import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.route.Journey;
import com.prifguide.route.Route;
import com.prifguide.route.TestPlayer;
import java.awt.image.BufferedImage;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuideCardTest {
    @Test void overlayStylePreservesNumbersAndLeavesSidebarIntact() {
        Journey journey = new Journey();
        journey.select(Route.lookup("mtaSpell"));
        journey.observe(TestPlayer.facts(3364, 3318));
        GuideCard hud = GuideCard.hud(), sidebar = GuideCard.sidebar();
        View initial = new View(journey, DisplaySettings.DEFAULT);
        BufferedImage original = hud.render(initial), side = sidebar.render(initial);
        assertNotEquals(0, original.getRGB(5, 5));
        for (int size = 11; size <= 20; size++) {
            View plain = new View(journey, new DisplaySettings(initial.show, new OverlayStyle(true, size)));
            assertEquals(initial.meters, plain.meters);
            assertSame(side, sidebar.render(plain));
            BufferedImage text = hud.render(plain);
            assertSame(text, hud.render(plain));
            assertEquals(0, text.getRGB(5, 5));
        }
        assertNotEquals(0, hud.render(initial).getRGB(5, 5));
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
