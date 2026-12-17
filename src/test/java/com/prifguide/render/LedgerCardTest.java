package com.prifguide.render;

import com.prifguide.PrifGuidePlugin;
import com.prifguide.quest.QuestGuidance;
import com.prifguide.quest.QuestItem;
import com.prifguide.render.ui.CardRow;
import com.prifguide.render.ui.CardRow.Item;
import com.prifguide.render.ui.CardRow.Text;
import com.prifguide.render.ui.Glyph;
import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.route.Facts;
import com.prifguide.route.Journey;
import com.prifguide.route.TestPlayer;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.FontManager;
import org.junit.jupiter.api.Test;
import static com.prifguide.quest.QuestItem.Scope.*;
import static com.prifguide.quest.QuestItem.Status.*;
import static com.prifguide.render.ui.Theme.*;
import static org.junit.jupiter.api.Assertions.*;

class LedgerCardTest {
    private static final DisplaySettings DEFAULT = DisplaySettings.DEFAULT;
    private final Journey journey = TestPlayer.arenaJourney();
    private final LedgerCard ledger = new LedgerCard(new LedgerIcons(id -> null));
    private final QuestItem cheese = new QuestItem(STEP, "1 x Cheese (multiple if you mess up)", MET,
        1985, 1, "Cheese (multiple if you mess up)", false);
    private final QuestItem magnet = new QuestItem(STEP, "1 x Magnet", MISSING, 2410, 1, "Magnet", false);
    private final QuestItem gloves = new QuestItem(QUEST, "1 x Leather gloves (equip)", MET, 1059, 1, "Leather gloves", true);
    private final QuestItem note = new QuestItem(QUEST, "Combat gear and food for monsters up to level 53", UNKNOWN);

    private View quest(DisplaySettings display, QuestItem... items) {
        return new View(journey, display, new QuestGuidance("Witch's House",
            "Get the magnet from the cupboard. Then go upstairs.", null, List.of(items)), null);
    }

    @Test void rendersHybridTypographyAndOnlyUnfinishedArenaGoalsInTheActiveRoom() {
        Facts f = journey.facts();
        f.insideRoom = true;
        f.xp.put(Skill.MAGIC, 247911);
        f.readings.clear();
        f.readings.put(journey.selected().counters.get(3), 145);
        journey.observe(f);
        View training = new View(journey, DEFAULT);
        List<CardRow> rows = ledger.rows(training);
        assertEquals(List.of(new Text("Bones to Peaches", FontManager.getRunescapeBoldFont().deriveFont(16f), GOLD, 18),
            training.meters.get(4), training.meters.get(0)), rows);
        assertEquals("145 / 300", training.meters.get(4).value);
        assertEquals("25,831 XP left", training.meters.get(0).value);
        BufferedImage image = ledger.render(training);
        assertEquals(222, image.getWidth());
        assertEquals(80, image.getHeight());
        assertSame(image, ledger.render(new View(journey, DEFAULT)));
        f.xp.put(Skill.MAGIC, 273781);
        assertEquals(60, ledger.render(new View(journey, DEFAULT)).getHeight());
        f.peaches = true;
        View unlocked = new View(journey, DEFAULT);
        assertEquals(List.of(rows.get(0), new Text("Spell unlocked", BODY, MINT, 17, Glyph.TICK)), ledger.rows(unlocked));
    }

    @Test void unreadableBalancesAndRedirectsStayVisible() {
        Facts f = journey.facts();
        f.readings.clear();
        f.point = new WorldPoint(3364, 3317, 0);
        journey.observe(f);
        View stairs = new View(journey, DEFAULT);
        List<CardRow> rows = ledger.rows(stairs);
        assertTrue(rows.containsAll(stairs.meters));
        assertTrue(rows.contains(new Text("Climb the east stairs", FontManager.getRunescapeBoldFont().deriveFont(16f), GOLD, 18)));
        assertTrue(rows.contains(new Text(stairs.bearing, SMALL, MINT, 15, Glyph.PATH)));
    }

    @Test void requirementsHaveSeparateHeadingsAndKeepTheFullSidebarIntact() {
        View view = quest(DEFAULT, gloves, note, cheese, magnet);
        List<CardRow> rows = ledger.rows(view);
        assertEquals(List.of(new Text("Get the magnet from the cupboard.", BODY, TEXT, 17),
            new CardRow.Heading("1 / 2", "REQUIRED NOW", null),
            new Item("Magnet", "Missing", Item.Mark.CIRCLE, null),
            new Item("Cheese", "Ready", Item.Mark.TICK, null),
            new CardRow.Heading("", "QUEST ITEMS", null),
            new Item("Leather gloves", "Equipped", Item.Mark.TICK, null)), rows.subList(1, rows.size()));
        View current = quest(DEFAULT.toggle(Display.QUEST_WIDE), gloves, note, cheese, magnet);
        assertEquals(rows.subList(0, 5), ledger.rows(current));
        GuideCard sidebar = GuideCard.sidebar();
        assertSame(sidebar.render(view), sidebar.render(current));
        assertTrue(sidebar.rows(view, view.style, false).contains(new Text("•  " + note.label, SMALL, SOFT, 15)));
        assertEquals(1, ledger.rows(quest(DEFAULT.toggle(Display.QUEST_ITEMS).toggle(Display.INSTRUCTION), magnet)).size());
    }

    @Test void readinessIncludesOverflowAndDistinguishesUnverifiedItems() {
        View view = quest(DEFAULT, new QuestItem(SECTION, "Knife", MET), new QuestItem(SECTION, "Egg", MET),
            new QuestItem(SECTION, "1 x Gloves (equip)", MISSING, 1059, 1, "Gloves", true),
            new QuestItem(SECTION, "50 x Coins", MISSING, 995, 50, "Coins", false),
            new QuestItem(SECTION, "1 x Log or 1 x Plank", UNKNOWN), gloves);
        List<CardRow> rows = ledger.rows(view);
        assertEquals(new CardRow.Heading("2 / 5", "SECTION ITEMS", null), rows.get(2));
        assertEquals(new Item("Gloves", "Equip", Item.Mark.CIRCLE, null), rows.get(3));
        assertEquals(new Item("50 × Coins", "Missing", Item.Mark.CIRCLE, null), rows.get(4));
        assertEquals(new Item("1 x Log or 1 x Plank", "Check", Item.Mark.DOT, null), rows.get(5));
        assertEquals(new Text("+2 more in sidebar", SMALL, SOFT, 15), rows.get(7));
    }

    @Test void delayedSpritesInvalidateOnlyThePendingCardAndScaleWithTheFont() {
        BufferedImage sprite = new BufferedImage(36, 32, BufferedImage.TYPE_INT_ARGB);
        LedgerCard hud = new LedgerCard(new LedgerIcons(id -> sprite));
        View view = quest(DEFAULT, gloves, magnet, cheese);
        BufferedImage pending = hud.render(view);
        sprite.setRGB(7, 6, 0xffff00ff);
        BufferedImage ready = hud.render(view);
        assertNotSame(pending, ready);
        assertSame(ready, hud.render(quest(DEFAULT, cheese, gloves, magnet)));
        assertEquals(0xffff00ff, ready.getRGB(20, 94));
        assertNotEquals(0xffff00ff, pending.getRGB(20, 94));
        for (int size = OverlayStyle.MIN_SIZE; size <= OverlayStyle.MAX_SIZE; size++) {
            DisplaySettings display = new DisplaySettings(view.show, view.style.withFontSize(size));
            BufferedImage card = hud.render(quest(display, magnet, cheese, gloves));
            assertEquals(Math.max(246, 246 * size / 13), card.getWidth());
            assertSame(card, hud.render(quest(display, magnet, cheese, gloves)));
        }
    }

    @Test void actualOverlayHonoursProfileSwitchesAndNeverLooksUpSpritesWhilePainting() {
        AtomicInteger calls = new AtomicInteger();
        GuideOverlay hud = new GuideOverlay(new PrifGuidePlugin(), id -> { calls.incrementAndGet(); return null; });
        Graphics2D g = new BufferedImage(520, 600, BufferedImage.TYPE_INT_ARGB).createGraphics();
        try {
            hud.update(quest(DEFAULT, cheese, magnet, gloves), false);
            assertEquals(new Dimension(246, 195), hud.render(g));
            assertEquals(new Dimension(246, 195), hud.render(g));
            assertEquals(3, calls.get());
            hud.update(quest(DEFAULT.toggle(Display.QUEST_WIDE), cheese, magnet, gloves), true);
            assertEquals(new Dimension(246, 138), hud.render(g));
            hud.update(quest(DisplaySettings.read("LEDGER", null, null), cheese), false);
            assertEquals(264, hud.render(g).width);
            hud.update(quest(DisplaySettings.read(null, "true", null), cheese), false);
            assertEquals(264, hud.render(g).width);
            hud.update(quest(DEFAULT.toggle(Display.HUD), cheese), false);
            assertNull(hud.render(g));
            hud.update(null, false);
            assertNull(hud.render(g));
            assertEquals(5, calls.get());
        } finally { g.dispose(); }
    }
}
