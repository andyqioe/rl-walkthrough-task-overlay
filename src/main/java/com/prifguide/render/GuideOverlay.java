package com.prifguide.render;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.function.IntFunction;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

public final class GuideOverlay extends Overlay {
    private final GuideCard glass = GuideCard.hud();
    private final LedgerCard ledger;
    private volatile BufferedImage card;

    public GuideOverlay(Plugin plugin, IntFunction<BufferedImage> items) {
        super(plugin);
        ledger = new LedgerCard(new LedgerIcons(items));
        setPosition(OverlayPosition.TOP_LEFT);
        setLayer(OverlayLayer.ABOVE_WIDGETS);
    }

    public void update(View view, boolean sidebarOpen) {
        if (view == null || !view.show.contains(Display.HUD)) card = null;
        else if (view.show.contains(Display.LEDGER) && !view.style.textOnly) card = ledger.render(view);
        else card = glass.render(view, sidebarOpen);
    }

    @Override public Dimension render(Graphics2D g) {
        BufferedImage image = card;
        if (image == null) return null;
        g.drawImage(image, 0, 0, null);
        return new Dimension(image.getWidth(), image.getHeight());
    }
}
