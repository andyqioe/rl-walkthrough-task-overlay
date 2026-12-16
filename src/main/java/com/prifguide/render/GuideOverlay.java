package com.prifguide.render;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

public final class GuideOverlay extends Overlay {
    private volatile BufferedImage card;
    private View rendered;

    public GuideOverlay(Plugin plugin) {
        super(plugin);
        setPosition(OverlayPosition.TOP_LEFT);
        setLayer(OverlayLayer.ABOVE_WIDGETS);
    }

    public void update(View v) {
        if (v == null || !v.show.contains(Display.HUD)) {
            rendered = null;
            card = null;
        } else if (!v.sameCard(rendered, false)) {
            card = Art.render(v, 264, false);
            rendered = v;
        }
    }

    @Override public Dimension render(Graphics2D g) {
        BufferedImage image = card;
        if (image == null) return null;
        g.drawImage(image, 0, 0, null);
        return new Dimension(image.getWidth(), image.getHeight());
    }
}
