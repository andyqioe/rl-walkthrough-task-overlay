package com.prifguide.render.ui;

import com.prifguide.render.ui.CardRow.Meter;
import com.prifguide.render.ui.CardRow.Text;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static com.prifguide.render.ui.Theme.*;
import static org.junit.jupiter.api.Assertions.*;

class CardRendererTest {
    @Test void cacheUsesVisibleContentAndCopiesTheCallersList() {
        CardRenderer renderer = new CardRenderer(180, CardRenderer.Surface.OVERLAY);
        List<CardRow> rows = new ArrayList<>();
        rows.add(new Text("Status", TITLE, TEXT, 19));
        rows.add(new Meter(MINT, "Collected", "2 / 4", 2, 4));
        BufferedImage first = renderer.render(rows);
        rows.clear();
        assertSame(first, renderer.render(List.of(
            new Text("Status", TITLE, TEXT, 19), new Meter(MINT, "Collected", "2 / 4", 1, 2))));
        assertNull(renderer.render(rows));
        assertNotSame(first, renderer.render(List.of(
            new Text("Status", TITLE, TEXT, 19), new Meter(MINT, "Collected", "2 / 4", 2, 4))));
    }

    @Test void changesToColorAndProgressRedrawEvenWhenTextIsUnchanged() {
        CardRenderer renderer = new CardRenderer(180, CardRenderer.Surface.OVERLAY);
        BufferedImage half = renderer.render(List.of(new Meter(MINT, "Progress", "Active", 1, 2)));
        BufferedImage full = renderer.render(List.of(new Meter(MINT, "Progress", "Active", 2, 2)));
        BufferedImage gold = renderer.render(List.of(new Meter(GOLD, "Progress", "Active", 2, 2)));
        int track = half.getHeight() - 12;
        assertEquals(GlassTheme.TIDE.edge.getRGB(), half.getRGB(130, track));
        assertEquals(half.getRGB(38, track), full.getRGB(38, track));
        Color mint = new Color(full.getRGB(130, track));
        Color yellow = new Color(gold.getRGB(130, track));
        assertTrue(mint.getGreen() > mint.getRed() && mint.getBlue() > mint.getRed());
        assertTrue(yellow.getRed() > yellow.getBlue() && yellow.getGreen() > yellow.getBlue());
        assertSame(gold, renderer.render(List.of(new Meter(GOLD, "Progress", "Active", 4, 2))));
        assertNotSame(gold, renderer.render(List.of(new Meter(GOLD, "Progress", "Finished", 4, 2))));
    }

    @Test void narrowCardsWrapTextAndMoveTheMeterValueBelowItsLabel() {
        CardRenderer narrow = new CardRenderer(120, CardRenderer.Surface.OVERLAY);
        CardRenderer wide = new CardRenderer(350, CardRenderer.Surface.OVERLAY);
        List<CardRow> text = List.of(new Text("A line of text with enough words to wrap", BODY, TEXT, 17));
        assertTrue(narrow.render(text).getHeight() > wide.render(text).getHeight());
        List<CardRow> meter = List.of(new Meter(MINT, "Completed", "12,345 / 50,000", 12345, 50000));
        CardRenderer stacked = new CardRenderer(150, CardRenderer.Surface.OVERLAY);
        // One row when wide, two when stacked, one more when the value itself wraps.
        int singleHeight = wide.render(meter).getHeight();
        int stackedHeight = stacked.render(meter).getHeight();
        assertTrue(stackedHeight > singleHeight);
        assertEquals(stackedHeight - singleHeight, narrow.render(meter).getHeight() - stackedHeight);
    }

    @Test void textOnlyRemovesPanelAndBarButPaintsBothMeterColumns() {
        CardRenderer renderer = new CardRenderer(264, CardRenderer.Surface.OVERLAY);
        List<CardRow> rows = List.of(new Meter(MINT, "Magic", "19,342 XP left", 1, 2));
        BufferedImage normal = renderer.render(rows);
        OverlayStyle plain = new OverlayStyle(true, 13);
        BufferedImage text = renderer.render(rows, plain);
        assertSame(text, renderer.render(rows, new OverlayStyle(true, 13)));
        assertTrue(text.getHeight() < normal.getHeight());
        assertEquals(0, text.getRGB(2, 11));
        int alpha = normal.getRGB(132, 4) >>> 24;
        assertTrue(alpha > 0 && alpha < 255);
        int left = 0, right = 0;
        for (int y = 0; y < text.getHeight(); y++) {
            // A panel, outline or progress bar would paint the gap between the columns.
            assertEquals(0, text.getRGB(132, y));
            for (int x = 0; x < text.getWidth(); x++) {
                if (text.getRGB(x, y) == 0) continue;
                if (x < 132) left++; else right++;
            }
        }
        assertTrue(left > 0 && right > 0);
        assertEquals(normal.getRGB(132, 4), renderer.render(rows).getRGB(132, 4));
    }

    @Test void fontSizeAloneChangesTheLayoutAndInvalidatesTheImage() {
        CardRenderer renderer = new CardRenderer(264, CardRenderer.Surface.OVERLAY);
        List<CardRow> meter = List.of(new Meter(MINT, "Alchemy", "273 / 300", 273, 300));
        for (boolean plain : new boolean[]{false, true}) {
            BufferedImage small = renderer.render(meter, new OverlayStyle(plain, 11));
            BufferedImage large = renderer.render(meter, new OverlayStyle(plain, 20));
            assertTrue(large.getHeight() > small.getHeight());
            assertTrue(large.getWidth() > small.getWidth());
            assertSame(large, renderer.render(meter, new OverlayStyle(plain, 20)));
        }
    }
}
