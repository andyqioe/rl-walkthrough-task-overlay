package com.prifguide.render;

import com.prifguide.render.ui.GlassTheme;
import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.render.ui.Theme;
import com.prifguide.route.Journey;
import com.prifguide.route.TestPlayer;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.EnumSet;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Native Java2D and Swing output on the same illustrated backdrop for each theme. */
class GlassPreviewTest {
    private static final int GAP = 16, HEADER = 46, HEIGHT = 700;

    @Test void renderGlassGallery() throws Exception {
        BufferedImage[] routes = new BufferedImage[GlassTheme.values().length];
        BufferedImage[] displays = new BufferedImage[routes.length];
        SwingUtilities.invokeAndWait(() -> {
            Journey journey = TestPlayer.arenaJourney();
            GuideCard hud = GuideCard.hud();
            // Hide completed steps to keep the active purchase in the visible part of the checklist.
            EnumSet<Display> visible = EnumSet.allOf(Display.class);
            visible.remove(Display.LEDGER);
            visible.remove(Display.CHECKED);
            for (GlassTheme theme : GlassTheme.values()) {
                DisplaySettings settings = new DisplaySettings(visible, OverlayStyle.DEFAULT.withTheme(theme));
                View view = new View(journey, settings);
                GuidePanel panel = new GuidePanel(settings, (key, action, selecting) -> action.accept(journey), ignored -> {});
                panel.onActivate();
                panel.showView("sample", view);
                BufferedImage card = hud.render(view, panel.showsInstruction());
                assertNotNull(card);
                assertTrue(card.getHeight() < HEIGHT - 100);
                assertEquals(theme != GlassTheme.TIDE, panel.showsInstruction());
                routes[theme.ordinal()] = scene(view, card, GuidePanelTest.paint(panel));
                GuidePanelTest.click(panel, "Display");
                displays[theme.ordinal()] = GuidePanelTest.paint(panel);
                panel.onDeactivate();
            }
        });
        if (Boolean.getBoolean("prif.preview")) {
            gallery("glass", routes);
            gallery("glass-display", displays);
        }
    }

    private static BufferedImage scene(View view, BufferedImage hud, BufferedImage sidebar) {
        int width = hud.getWidth() + 2 * GAP;
        BufferedImage image = new BufferedImage(width + sidebar.getWidth(), HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            Theme.prepare(g);
            landscape(g, width);
            g.drawImage(hud, GAP, GAP, null);
            BufferedImage label = Markers.labelImage(view.waypoint.label, view.style);
            g.drawImage(label, (width - label.getWidth()) / 2, HEIGHT - 100 - label.getHeight(), null);
            g.drawImage(sidebar, width, 0, null);
        } finally { g.dispose(); }
        return image;
    }

    private static void gallery(String name, BufferedImage[] images) throws IOException {
        int width = GAP, height = 0;
        for (BufferedImage image : images) {
            width += image.getWidth() + GAP;
            height = Math.max(height, image.getHeight());
        }
        BufferedImage strip = new BufferedImage(width, HEADER + height + GAP, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = strip.createGraphics();
        try {
            Theme.prepare(g);
            g.setColor(new Color(0x10151C));
            g.fillRect(0, 0, width, strip.getHeight());
            g.setFont(Theme.TITLE);
            int x = GAP;
            for (GlassTheme theme : GlassTheme.values()) {
                BufferedImage image = images[theme.ordinal()];
                g.setColor(theme.accent);
                g.fillOval(x + 2, 19, 10, 10);
                g.setColor(Theme.TEXT);
                g.drawString(theme.label, x + 21, 29);
                g.setClip(new RoundRectangle2D.Float(x, HEADER, image.getWidth(), image.getHeight(), 24, 24));
                g.drawImage(image, x, HEADER, null);
                g.setClip(null);
                x += image.getWidth() + GAP;
            }
        } finally { g.dispose(); }
        ImageIO.write(strip, "png", new File("target/" + name + ".png"));
    }

    private static void landscape(Graphics2D g, int width) {
        g.setPaint(new LinearGradientPaint(0, 0, 0, HEIGHT, new float[]{0, .43f, .65f, 1},
            new Color[]{new Color(0x26546B), new Color(0x5EA7AC), new Color(0xFFD5A2), new Color(0x937F91)}));
        g.fillRect(0, 0, width, HEIGHT);
        int sun = width * 2 / 3;
        g.setPaint(new RadialGradientPaint(sun, 423, 200, new float[]{0, 1},
            new Color[]{new Color(0xFFF2B5), new Color(0x00FFB879, true)}));
        g.fillRect(0, 0, width, HEIGHT);
        g.setColor(new Color(0xFFF6DB));
        g.fillOval(sun - 24, 399, 48, 48);
        g.setColor(new Color(0x777D8B));
        g.fillPolygon(new int[]{0, 68, 102, 155, 199, width, width, 0},
            new int[]{449, 395, 439, 473, 459, 414, HEIGHT, HEIGHT}, 8);
        g.setColor(new Color(0x3A6374));
        g.fillPolygon(new int[]{0, 25, 95, 148, 205, width, width, 0},
            new int[]{431, 418, 477, 497, 473, 450, HEIGHT, HEIGHT}, 8);
        g.setPaint(new GradientPaint(0, 510, new Color(0x7EA2A3), 0, HEIGHT, new Color(0x17485C)));
        g.fillRect(0, 510, width, HEIGHT - 510);
        g.setColor(new Color(0x174555));
        g.fillPolygon(new int[]{0, 39, 88, 128, 0}, new int[]{456, 476, 522, 535, 556}, 5);
        g.fillPolygon(new int[]{width, width - 51, width - 107, width}, new int[]{474, 493, 517, 521}, 4);
    }
}
