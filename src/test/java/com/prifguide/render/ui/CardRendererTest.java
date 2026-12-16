package com.prifguide.render.ui;

import com.prifguide.render.ui.CardRow.Meter;
import com.prifguide.render.ui.CardRow.Text;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static com.prifguide.render.ui.Theme.*;
import static org.junit.jupiter.api.Assertions.*;

class CardRendererTest {
    @Test void cacheUsesVisibleContentAndCopiesTheCallersList() {
        CardRenderer renderer = new CardRenderer(180, PANEL);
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
        CardRenderer renderer = new CardRenderer(180, PANEL);
        BufferedImage half = renderer.render(List.of(new Meter(MINT, "Progress", "Active", 1, 2)));
        BufferedImage full = renderer.render(List.of(new Meter(MINT, "Progress", "Active", 2, 2)));
        BufferedImage gold = renderer.render(List.of(new Meter(GOLD, "Progress", "Active", 2, 2)));
        assertEquals(EDGE.getRGB(), half.getRGB(130, 30));
        assertEquals(MINT.getRGB(), full.getRGB(130, 30));
        assertEquals(GOLD.getRGB(), gold.getRGB(130, 30));
        assertSame(gold, renderer.render(List.of(new Meter(GOLD, "Progress", "Active", 4, 2))));
        assertNotSame(gold, renderer.render(List.of(new Meter(GOLD, "Progress", "Finished", 4, 2))));
    }

    @Test void narrowCardsWrapTextAndMoveTheMeterValueBelowItsLabel() {
        CardRenderer narrow = new CardRenderer(120, PANEL);
        CardRenderer wide = new CardRenderer(350, INK);
        List<CardRow> text = List.of(new Text("A line of text with enough words to wrap", BODY, TEXT, 17));
        assertTrue(narrow.render(text).getHeight() > wide.render(text).getHeight());
        List<CardRow> meter = List.of(new Meter(MINT, "Completed", "12,345 / 50,000", 12345, 50000));
        assertEquals(14, narrow.render(meter).getHeight() - wide.render(meter).getHeight());
    }
}
