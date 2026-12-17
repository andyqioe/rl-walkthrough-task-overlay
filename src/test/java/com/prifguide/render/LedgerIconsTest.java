package com.prifguide.render;

import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;
import net.runelite.client.util.AsyncBufferedImage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LedgerIconsTest {
    @Test void retriesBlankAsyncSpritesAndCachesIndependentCopiesByItemAndSize() {
        AsyncBufferedImage sprite = new AsyncBufferedImage(null, 36, 32, BufferedImage.TYPE_INT_ARGB);
        AtomicInteger calls = new AtomicInteger();
        LedgerIcons icons = new LedgerIcons(id -> {
            calls.incrementAndGet();
            return sprite;
        });
        assertNull(icons.image(1985, 18));
        for (int y = 1; y < 7; y++) {
            for (int x = 2; x < 14; x++) sprite.setRGB(x, y, 0xFFFFFF00);
        }
        sprite.loaded();
        BufferedImage first = icons.image(1985, 18);
        assertEquals(18, first.getWidth());
        assertEquals(18, first.getHeight());
        assertEquals(0, first.getRGB(0, 3));
        assertEquals(0xFFFFFF00, first.getRGB(0, 4));
        assertEquals(0xFFFFFF00, first.getRGB(17, 12));
        assertEquals(0, first.getRGB(17, 13));
        assertSame(first, icons.image(1985, 18));
        assertEquals(2, calls.get());

        sprite.setRGB(2, 1, 0xFF008080);
        assertEquals(0xFF00C0C0, icons.image(2404, 18).getRGB(0, 4));
        assertEquals(0xFFFFFF00, first.getRGB(0, 4));
        assertEquals(24, icons.image(1985, 24).getWidth());
        assertSame(first, icons.image(1985, 18));
    }

    @Test void skipsMissingIdsAndRetriesFailedLookups() {
        AtomicInteger calls = new AtomicInteger();
        LedgerIcons icons = new LedgerIcons(id -> {
            if (calls.incrementAndGet() == 1) throw new IllegalStateException();
            if (calls.get() == 2) return null;
            BufferedImage sprite = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
            sprite.setRGB(0, 0, 0x80FFFFFF);
            return sprite;
        });
        assertNull(icons.image(-1, 16));
        assertNull(icons.image(1985, 0));
        assertEquals(0, calls.get());
        assertNull(icons.image(1985, 16));
        assertNull(icons.image(1985, 16));
        assertEquals(0x80FFFFFF, icons.image(1985, 16).getRGB(8, 8));
    }
}
