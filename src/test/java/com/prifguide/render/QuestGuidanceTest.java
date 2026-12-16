package com.prifguide.render;

import com.prifguide.PrifGuidePlugin;
import com.prifguide.data.Waypoint;
import com.prifguide.quest.QuestGuidance;
import com.prifguide.render.ui.CardRow;
import com.prifguide.render.ui.GlassTheme;
import com.prifguide.render.ui.Glyph;
import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.render.ui.Theme;
import com.prifguide.route.Journey;
import com.prifguide.route.TestPlayer;
import java.util.EnumSet;
import java.util.List;
import net.runelite.client.ui.overlay.worldmap.WorldMapPoint;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestGuidanceTest {
    private final Journey journey = TestPlayer.arenaJourney();
    private final QuestGuidance quest = new QuestGuidance("Cook's Assistant", "Talk to the Cook.",
        Waypoint.at("Cook", 3206, 3214, 0));

    @Test void oneQuestStepReplacesTheWalkthroughOnBothSurfaces() {
        String before = journey.encode();
        GuideCard hud = GuideCard.hud(), sidebar = GuideCard.sidebar();
        for (GlassTheme theme : GlassTheme.values()) {
            OverlayStyle style = OverlayStyle.DEFAULT.withTheme(theme);
            DisplaySettings settings = new DisplaySettings(DisplaySettings.DEFAULT.visible, style);
            View live = new View(journey, settings, quest, null);
            assertTrue(live.followingQuest);
            assertTrue(live.meters.isEmpty());
            assertEquals("Cook  ·  plane 0", live.bearing);
            assertEquals(quest.waypoint.tile, live.sceneTarget);
            CardRow heading = new CardRow.Heading("QUEST HELPER", quest.name, Glyph.COMPASS);
            CardRow text = new CardRow.Text(quest.instruction, style.body, Theme.TEXT, style.body.getSize() + 4);
            for (GuideCard card : List.of(hud, sidebar)) {
                assertTrue(card.rows(live, style, false).containsAll(List.of(heading, text)));
                assertNotNull(card.render(live));
            }
            View hidden = new View(journey, settings.toggle(Display.INSTRUCTION), quest, null);
            assertFalse(hud.rows(hidden, style, false).contains(text));
            assertTrue(sidebar.rows(hidden, style, false).contains(text));
            View off = new View(journey, settings.toggle(Display.QUEST_HELPER), quest, null);
            assertFalse(off.followingQuest);
            assertEquals(journey.guidance().title, off.title);
            assertEquals(new View(journey, settings).meters, off.meters);
        }
        assertEquals(before, journey.encode());
    }

    @Test void pausingRestoresTheRouteAndResumingUsesTheLatestQuestTarget() {
        DisplaySettings display = DisplaySettings.DEFAULT;
        View paused = new View(journey, display, quest, null, true);
        assertTrue(paused.questPaused);
        assertFalse(paused.followingQuest);
        assertSame(paused.step.waypoint, paused.waypoint);
        assertEquals(paused.step.instruction, paused.instruction);

        QuestGuidance next = new QuestGuidance(quest.name, "Collect the egg.", Waypoint.at("Egg", 3229, 3299, 0));
        View resumed = new View(journey, display, next, null, false);
        assertTrue(resumed.followingQuest);
        assertEquals(next.instruction, resumed.instruction);
        assertEquals(next.waypoint.tile, resumed.sceneTarget);
    }

    @Test void pinsMoveWithTheQuestClearForDialogueAndReturnToTheWalkthrough() {
        // Only the world map is enabled. A disabled path or highlight must never touch the client.
        DisplaySettings display = new DisplaySettings(EnumSet.of(Display.QUEST_HELPER, Display.BEARING, Display.MAP),
            OverlayStyle.DEFAULT);
        Pins pins = new Pins();
        Markers markers = new Markers(new PrifGuidePlugin(), null, pins);
        View walkthrough = new View(journey, display);
        markers.update(walkthrough);
        assertEquals(walkthrough.step.waypoint.tile, pins.current.getWorldPoint());
        markers.update(new View(journey, display, quest, null));
        assertEquals(quest.waypoint.tile, pins.current.getWorldPoint());
        QuestGuidance next = new QuestGuidance(quest.name, "Collect the egg.", Waypoint.at("Egg", 3229, 3299, 0));
        markers.update(new View(journey, display, next, null));
        assertEquals(next.waypoint.tile, pins.current.getWorldPoint());
        assertEquals("Egg", pins.current.getTooltip());
        QuestGuidance dialog = new QuestGuidance(quest.name, "Finish the conversation.", null);
        View text = new View(journey, display, dialog, null);
        markers.update(text);
        assertTrue(text.followingQuest);
        assertNull(text.bearing);
        assertNull(text.sceneTarget);
        assertNull(pins.current);
        markers.update(new View(journey, display, quest, null));
        markers.update(new View(journey, display.toggle(Display.MAP), quest, null));
        assertNull(pins.current);
        markers.update(new View(journey, display, quest, null));
        markers.update(new View(journey, display, null, null));
        assertEquals(walkthrough.waypoint.tile, pins.current.getWorldPoint());
        markers.update(null);
        assertNull(pins.current);
    }

    private static class Pins extends WorldMapPointManager {
        WorldMapPoint current;
        @Override public void add(WorldMapPoint pin) {
            assertNull(current, "Remove the previous pin first");
            current = pin;
        }
        @Override public void remove(WorldMapPoint pin) {
            assertSame(current, pin);
            current = null;
        }
    }
}
