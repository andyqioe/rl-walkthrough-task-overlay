package com.prifguide.render;

import com.prifguide.route.Journey;
import com.prifguide.route.Route;
import com.prifguide.route.TestPlayer;
import java.awt.image.BufferedImage;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuideCardTest {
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
