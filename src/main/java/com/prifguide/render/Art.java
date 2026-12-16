package com.prifguide.render;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** Shared, resolution-independent drawing for the game HUD and narrow RuneLite sidebar. */
public final class Art {
    static final Color INK = new Color(0x141D23);
    static final Color PANEL = new Color(0x202D34);
    static final Color EDGE = new Color(0x34454E);
    static final Color TEXT = new Color(0xF0F4F4);
    static final Color SOFT = new Color(0xB2C3CB);
    static final Color MINT = new Color(0x61E3C5);
    static final Color GOLD = new Color(0xFFCB72);
    static final Color WARN = new Color(0xFF9E89);
    static final Font SMALL = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    static final Font TITLE = BODY.deriveFont(Font.BOLD, 15f);

    static void prepare(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    public static BufferedImage icon() {
        BufferedImage i = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = i.createGraphics();
        prepare(g);
        g.setColor(INK);
        g.fillOval(1, 1, 22, 22);
        g.setColor(MINT);
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(2, 2, 20, 20);
        g.fillPolygon(new int[]{4, 11, 16}, new int[]{17, 6, 17}, 3);
        g.setColor(GOLD);
        g.fillPolygon(new int[]{11, 16, 21}, new int[]{17, 10, 17}, 3);
        g.dispose();
        return i;
    }

    static List<String> wrap(FontMetrics fm, String text, int width) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : text.split(" ")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && fm.stringWidth(next) > width) {
                lines.add(line);
                line = word;
            } else line = next;
        }
        if (!line.isEmpty()) lines.add(line);
        return lines;
    }

    private static int paragraph(Graphics2D g, int y, Font font, Color c, String s, int width, int leading) {
        if (s == null) return y;
        g.setFont(font);
        g.setColor(c);
        for (String line : wrap(g.getFontMetrics(), s, width)) {
            g.drawString(line, 11, y + g.getFontMetrics().getAscent());
            y += leading;
        }
        return y + 4;
    }

    // Paint directly on the sidebar or on a RuneLite overlay. A measure pass determines the height.
    static int card(Graphics2D g, View v, int width, boolean sidebar) {
        prepare(g);
        int inner = width - 22;
        int y = paragraph(g, 10, SMALL, MINT, v.step.group.title.toUpperCase(java.util.Locale.ROOT), inner, 14);
        y = paragraph(g, y, TITLE, TEXT, v.step.title, inner, 19);
        y = paragraph(g, y, BODY, TEXT, v.instruction(sidebar), inner, 17);
        y = paragraph(g, y, SMALL, WARN, v.warning, inner, 15);
        y = paragraph(g, y, SMALL, MINT, v.bearing, inner, 15);
        for (View.Meter meter : v.meters) {
            Color color = meter.type == Display.GP ? GOLD : meter.type == Display.TRIP ? new Color(0xA8C5FF) : MINT;
            g.setFont(SMALL);
            FontMetrics fm = g.getFontMetrics();
            g.setColor(TEXT);
            g.drawString(meter.label, 11, y + 13);
            if (fm.stringWidth(meter.value) + fm.stringWidth(meter.label) + 5 > inner) y += 14;
            g.setColor(color);
            g.drawString(meter.value, width - 11 - fm.stringWidth(meter.value), y + 13);
            g.setColor(EDGE);
            g.fillRoundRect(11, y + 18, inner, 4, 4, 4);
            g.setColor(color);
            g.fillRoundRect(11, y + 18, (int) Math.round(inner * meter.fraction), 4, 4, 4);
            y += 28;
        }
        y = paragraph(g, y, SMALL, SOFT, v.tripInfo, inner, 15);
        y = paragraph(g, y, SMALL, SOFT, v.supplies, inner, 15);
        return y + 5;
    }

    static BufferedImage render(View v, int width, boolean sidebar) {
        BufferedImage draft = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D measure = draft.createGraphics();
        int height = card(measure, v, width, sidebar);
        measure.dispose();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        prepare(g);
        g.setColor(sidebar ? PANEL : new Color(15, 25, 31, 229));
        g.fillRoundRect(0, 0, width, height, 12, 12);
        g.setColor(EDGE);
        g.drawRoundRect(0, 0, width - 1, height - 1, 12, 12);
        card(g, v, width, sidebar);
        g.dispose();
        return result;
    }
}
