package com.prifguide.render.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.Shape;

/** Shared paint settings for cards, Swing controls and map markers. */
public final class Theme {
    private Theme() {}

    public static final Color BLUE = new Color(0xA8C5FF);
    public static final Color INK = new Color(0x141D23);
    public static final Color PANEL = new Color(0x202D34);
    public static final Color EDGE = new Color(0x34454E);
    public static final Color TEXT = new Color(0xF0F4F4);
    public static final Color SOFT = new Color(0xB2C3CB);
    public static final Color MINT = new Color(0x61E3C5);
    public static final Color GOLD = new Color(0xFFCB72);
    public static final Color WARN = new Color(0xFF9E89);
    public static final Font SMALL = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font TITLE = BODY.deriveFont(Font.BOLD, 15f);

    /** The caller disposes the copy after drawing. */
    public static Graphics2D copy(Graphics source) {
        Graphics2D copy = (Graphics2D) source.create();
        prepare(copy);
        return copy;
    }

    public static void highlight(Graphics2D g, Shape shape, Color fill, Color outline) {
        if (shape == null) return;
        g.setColor(fill);
        g.fill(shape);
        g.setColor(outline);
        g.draw(shape);
    }

    /** A one-pixel outline keeps unbacked text legible over bright scenery. */
    public static void drawText(Graphics2D g, String text, int x, int y, boolean outlined) {
        if (outlined) {
            Paint foreground = g.getPaint();
            g.setColor(INK);
            g.drawString(text, x - 1, y);
            g.drawString(text, x + 1, y);
            g.drawString(text, x, y - 1);
            g.drawString(text, x, y + 1);
            g.setPaint(foreground);
        }
        g.drawString(text, x, y);
    }

    public static void prepare(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}
