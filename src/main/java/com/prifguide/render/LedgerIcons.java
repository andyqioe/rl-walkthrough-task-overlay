package com.prifguide.render;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;
import net.runelite.client.util.ImageUtil;

/** Client-thread item sprites for Ledger. Only the scaled copies reach the HUD. */
final class LedgerIcons {
    private final IntFunction<BufferedImage> sprites;
    private final Map<Long, BufferedImage> icons = new LinkedHashMap<>(16, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Long, BufferedImage> eldest) {
            return size() > 128;
        }
    };

    LedgerIcons(IntFunction<BufferedImage> sprites) {
        this.sprites = sprites;
    }

    /** Call during each client update. A null result leaves the item eligible for retry next tick. */
    BufferedImage image(int itemId, int size) {
        if (itemId < 0 || size <= 0) return null;
        long key = ((long) itemId << 32) | size;
        return icons.computeIfAbsent(key, ignored -> load(itemId, size));
    }

    private BufferedImage load(int itemId, int size) {
        BufferedImage source;
        try {
            source = sprites.apply(itemId);
        } catch (RuntimeException unavailable) {
            // An invalid helper ID or a temporarily unavailable sprite should leave the text usable.
            return null;
        }
        if (source == null) return null;

        // RuneLite returns a transparent AsyncBufferedImage until the sprite is ready.
        // Trim the inventory slot padding so even small items fill their icon slot.
        int left = source.getWidth(), top = source.getHeight(), right = -1, bottom = -1;
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                if ((source.getRGB(x, y) >>> 24) == 0) continue;
                left = Math.min(left, x);
                top = Math.min(top, y);
                right = Math.max(right, x);
                bottom = y;
            }
        }
        if (right < 0) return null;

        int w = right - left + 1, h = bottom - top + 1;
        double scale = (double) size / Math.max(w, h);
        int width = Math.max(1, (int) Math.round(w * scale));
        int height = Math.max(1, (int) Math.round(h * scale));
        int x = (size - width) / 2, y = (size - height) / 2;
        BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(source, x, y, x + width, y + height, left, top, right + 1, bottom + 1, null);
        } finally {
            g.dispose();
        }
        // Inventory sprites are shaded for a much lighter background than Ledger.
        return ImageUtil.luminanceScale(icon, 1.5f);
    }
}
