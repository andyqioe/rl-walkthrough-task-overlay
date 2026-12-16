package com.prifguide.render.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;

/** Small, resolution-independent marks for titles, destinations and progress. */
public enum Glyph {
    COMPASS, PEACH, PATH, PIN, SPARK, LAYERS, SKULL, GEM, FLASK, TICK, CLOCK;

    public void draw(Graphics2D graphics, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.translate(x, y);
            g.scale(size / 24d, size / 24d);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(color);
            switch (this) {
                case PEACH:
                    g.setColor(new Color(0x97D978));
                    g.fillOval(5, 1, 7, 5);
                    g.fillOval(12, 1, 7, 5);
                    g.setPaint(new RadialGradientPaint(8, 9, 14, new float[]{0, .48f, 1},
                        new Color[]{new Color(0xFFF6BA), new Color(0xFFAD69), new Color(0xEF5352)}));
                    g.fillOval(2, 5, 13, 15);
                    g.fillOval(9, 5, 13, 15);
                    g.fillPolygon(new int[]{3,12,21}, new int[]{16,23,16}, 3);
                    g.setPaint(new GradientPaint(12, 6, new Color(0xD76748), 13, 18, new Color(0x00FA734E, true)));
                    g.setStroke(new BasicStroke(1));
                    g.drawArc(6, 6, 9, 11, -66, 135);
                    break;
                case COMPASS:
                    g.drawOval(2, 2, 20, 20);
                    g.fillPolygon(new int[]{18, 14, 6, 10}, new int[]{6, 14, 18, 10}, 4);
                    break;
                case PATH:
                    g.fillPolygon(new int[]{2,22,15,11}, new int[]{10,2,22,14}, 4);
                    break;
                case PIN:
                    g.drawArc(4, 2, 16, 16, -40, 260);
                    g.drawPolyline(new int[]{6,12,18}, new int[]{15,22,15}, 3);
                    g.drawOval(9, 7, 6, 6);
                    break;
                case SPARK:
                    g.fillPolygon(new int[]{9,12,21,12,9,6,0,6}, new int[]{4,11,14,17,24,17,14,11}, 8);
                    g.drawLine(18,1,18,8);
                    g.drawLine(15,4,21,4);
                    break;
                case LAYERS:
                    g.drawPolygon(new int[]{2,12,22,12}, new int[]{7,2,7,12}, 4);
                    for (int d : new int[]{12, 17}) g.drawPolyline(new int[]{2,12,22}, new int[]{d,d+5,d}, 3);
                    break;
                case SKULL:
                    g.drawArc(3, 2, 18, 17, -44, 268);
                    g.drawPolyline(new int[]{6,7,17,18}, new int[]{17,21,21,17}, 4);
                    g.fillOval(7, 10, 3, 4);
                    g.fillOval(14, 10, 3, 4);
                    g.drawLine(12, 18, 12, 21);
                    break;
                case GEM:
                    g.drawPolygon(new int[]{2,6,18,22,12}, new int[]{9,3,3,9,21}, 5);
                    g.drawLine(2, 9, 22, 9);
                    g.drawPolygon(new int[]{8,12,16,12}, new int[]{9,3,9,21}, 4);
                    break;
                case FLASK:
                    g.drawLine(8, 2, 16, 2);
                    g.drawPolyline(new int[]{10,10,3,4,20,21,14,14}, new int[]{2,10,19,21,21,19,10,2}, 8);
                    g.drawLine(7, 15, 17, 15);
                    break;
                case TICK:
                    g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawPolyline(new int[]{4,10,20}, new int[]{12,18,7}, 3);
                    break;
                case CLOCK:
                    g.drawOval(4, 5, 16, 16);
                    g.drawLine(9, 2, 15, 2);
                    g.drawPolyline(new int[]{12,12,15}, new int[]{8,13,15}, 3);
                    break;
            }
        } finally { g.dispose(); }
    }
}
