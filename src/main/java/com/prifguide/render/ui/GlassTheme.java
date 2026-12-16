package com.prifguide.render.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;

/** Shared materials for the HUD, Swing sidebar and scene labels. */
public enum GlassTheme {
    // Surface colors, type, accents, navigation and the translucent pane's corner tints.
    TIDE("Tide", 0x102629, 0x223839, 0x31594F,
        0xF7FFFD, 0xC0D6D3, 0x435B5B,
        0x78F5D0, 0x083E34, 0xFFD386, 0xFFA393, 0x9CD8FF,
        0x68FFDA, 0x88FFE3, 0xDD395453, 0xDA204449),
    PEARL("Pearl", 0xE3E8F1, 0xF5F8FF, 0xFFFFFF,
        0x101D36, 0x405370, 0xB9C7DB,
        0x075BCD, 0xFFFFFF, 0x984500, 0xB32B24, 0x14547E,
        0x1985FF, 0xAADFFF, 0xF1FFFFFF, 0xE8DCEAFF),
    PRISM("Prism", 0x2B223E, 0x453753, 0x5E4970,
        0xFFF8FF, 0xE2D5EE, 0x685475,
        0xE4C9FF, 0x351E56, 0xFFDA92, 0xFFABBD, 0x95DCFF,
        0xE6BCFF, 0xEBCFFF, 0xE33A5380, 0xE6723C71);

    public final String label;
    public final Color base, surface, selected, text, muted, edge, accent, onAccent, gold, warning, path, plainAccent;
    public final Color tileFill;
    private final Color blue;
    private final Color[] pane, rim;
    private static final float[] STOPS = {0, .28f, .68f, 1};
    private static final BasicStroke HAIRLINE = new BasicStroke(1f);
    private static final BasicStroke BEVEL = new BasicStroke(2f);
    private static final Color SOFT_LIGHT = new Color(255, 255, 255, 22);

    GlassTheme(String label, int base, int surface, int selected, int text, int muted, int edge,
               int accent, int onAccent, int gold, int warning, int blue,
               int path, int plainAccent, int upperTint, int lowerTint) {
        this.label = label;
        this.base = new Color(base);
        this.surface = new Color(surface);
        this.selected = new Color(selected);
        this.text = new Color(text);
        this.muted = new Color(muted);
        this.edge = new Color(edge);
        this.accent = new Color(accent);
        this.onAccent = new Color(onAccent);
        this.gold = new Color(gold);
        this.warning = new Color(warning);
        this.blue = new Color(blue);
        this.path = new Color(path);
        this.plainAccent = new Color(plainAccent);
        tileFill = new Color(0x33000000 | path, true);
        pane = new Color[]{new Color(upperTint, true), new Color(0xDF000000 | base, true),
            new Color(0xD6000000 | base, true), new Color(lowerTint, true)};
        rim = new Color[]{Color.WHITE, new Color(0x65FFFFFF, true),
            new Color(0x30FFFFFF, true), new Color(0xE5000000 | plainAccent, true)};
    }

    /** Preserve the meaning of a meter when moving it between light and dark backgrounds. */
    public Color meter(Color original) {
        if (Theme.MINT.equals(original)) return accent;
        if (Theme.BLUE.equals(original)) return blue;
        if (Theme.GOLD.equals(original)) return gold;
        if (Theme.WARN.equals(original)) return warning;
        if (Theme.TEXT.equals(original)) return text;
        if (Theme.SOFT.equals(original)) return muted;
        return original;
    }

    /** A translucent wash, inset reflection and narrow specular rim, all inside the supplied bounds. */
    public void paint(Graphics2D graphics, int x, int y, int width, int height, int radius) {
        if (width < 2 || height < 2) return;
        Graphics2D g = Theme.copy(graphics);
        try {
            int arc = Math.min(Math.min(width, height), 2 * radius);
            RoundRectangle2D outline = new RoundRectangle2D.Float(x + .5f, y + .5f, width - 1, height - 1, arc, arc);
            g.setPaint(new LinearGradientPaint(x, y, x + width, y + height, STOPS, pane));
            g.fill(outline);
            g.setStroke(BEVEL);
            g.setColor(SOFT_LIGHT);
            g.drawRoundRect(x + 2, y + 2, width - 4, height - 4, arc - 3, arc - 3);
            g.setStroke(HAIRLINE);
            g.setPaint(new LinearGradientPaint(x, y, x + width, y + height, STOPS, rim));
            g.draw(outline);
        } finally { g.dispose(); }
    }

    /** Clockwise progress from twelve o'clock, with the full stroke inside the diameter. */
    public void ring(Graphics2D graphics, int x, int y, int diameter, double fraction, Color color) {
        if (diameter <= 0) return;
        Graphics2D g = Theme.copy(graphics);
        try {
            float stroke = Math.max(2, diameter * .085f);
            g.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            float size = diameter - stroke;
            Arc2D arc = new Arc2D.Float(x + stroke / 2, y + stroke / 2, size, size, 90, -360, Arc2D.OPEN);
            g.setColor(edge);
            g.draw(arc);
            if (fraction > 0) {
                arc.setAngleExtent(-360 * Math.min(1, fraction));
                g.setColor(color);
                g.draw(arc);
            }
        } finally { g.dispose(); }
    }
}
