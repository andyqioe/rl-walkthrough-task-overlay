package com.prifguide.render;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

public final class GuideOverlay extends Overlay {
    private final GuideCard renderer = GuideCard.hud();
    private volatile BufferedImage card;

    public GuideOverlay(Plugin plugin) {
        super(plugin);
        setPosition(OverlayPosition.TOP_LEFT);
        setLayer(OverlayLayer.ABOVE_WIDGETS);
    }

    public void update(View view, boolean sidebarOpen) {
        card = renderer.render(view, sidebarOpen);
    }

    @Override public Dimension render(Graphics2D g) {
        BufferedImage image = card;
        if (image == null) return null;
        g.drawImage(image, 0, 0, null);
        return new Dimension(image.getWidth(), image.getHeight());
    }
}
