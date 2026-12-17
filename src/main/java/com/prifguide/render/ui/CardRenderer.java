package com.prifguide.render.ui;

import com.prifguide.render.ui.CardRow.Heading;
import com.prifguide.render.ui.CardRow.Meter;
import com.prifguide.render.ui.CardRow.Rings;
import com.prifguide.render.ui.CardRow.Text;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import static com.prifguide.render.ui.Theme.*;

/** One surface and its last rendered image, owned by the drawing thread. */
public final class CardRenderer {
    public enum Surface { OVERLAY, INSET, LEDGER }

    private final BufferedImage metrics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    private final int baseWidth;
    private final Surface surface;
    private OverlayStyle previousStyle = OverlayStyle.DEFAULT;
    private List<CardRow> previous = List.of();
    private BufferedImage image;

    public CardRenderer(int width, Surface surface) {
        if (width < 96) throw new IllegalArgumentException("Card too narrow for a header");
        this.baseWidth = width;
        this.surface = surface;
    }

    public BufferedImage render(List<? extends CardRow> rows) {
        return render(rows, OverlayStyle.DEFAULT);
    }

    public BufferedImage render(List<? extends CardRow> rows, OverlayStyle style) {
        if (!previousStyle.equals(style) || !previous.equals(rows)) {
            List<CardRow> snapshot = List.copyOf(rows);
            image = snapshot.isEmpty() ? null : paint(snapshot, style);
            previous = snapshot;
            previousStyle = style;
        }
        return image;
    }

    private BufferedImage paint(List<CardRow> rows, OverlayStyle style) {
        int width = Math.max(baseWidth, baseWidth * style.fontSize / BODY.getSize());
        Graphics2D measure = metrics.createGraphics();
        try {
            prepare(measure);
            if (surface == Surface.LEDGER) return new LedgerLayout(measure, width, style).paint(rows);
            Layout layout = new Layout(measure, width, surface, style);
            int from = 0;
            for (int i = 0; i <= rows.size(); i++) {
                if (i == rows.size() || rows.get(i) == CardRow.BREAK) {
                    if (from < i) layout.pane(rows.subList(from, i));
                    from = i + 1;
                }
            }
            return layout.image();
        } finally { measure.dispose(); }
    }

    /** Measure once. Each drawing operation retains its exact font, baseline and bounds. */
    private static final class Layout {
        private final Graphics2D measure;
        private final List<Consumer<Graphics2D>> draws = new ArrayList<>();
        private final OverlayStyle style;
        private final GlassTheme theme;
        private final boolean inset, plain;
        private final int width, pad, inner;
        private int y;

        Layout(Graphics2D measure, int width, Surface surface, OverlayStyle style) {
            this.measure = measure;
            this.width = width;
            this.style = style;
            this.theme = style.theme;
            inset = surface == Surface.INSET;
            plain = style.textOnly;
            pad = inset || plain ? 10 : 15;
            inner = width - pad * 2;
        }

        void pane(List<CardRow> rows) {
            if (y != 0) y += 8;
            int top = y, start = draws.size();
            boolean pill = rows.size() == 1;
            int margin = pill || plain ? 9 : inset ? 11 : 15;
            int paneWidth = width;
            if (pill && rows.get(0) instanceof Text) {
                Text text = (Text) rows.get(0);
                paneWidth = Math.min(width, 2 * pad + measure.getFontMetrics(text.font).stringWidth(text.text)
                    + (text.glyph == null ? 0 : style.fontSize + 6));
            }
            y += margin;
            CardRow prior = null;
            for (CardRow row : rows) {
                if (prior != null) {
                    boolean counters = row instanceof Meter && prior instanceof Meter;
                    y += plain ? 4 : counters ? 6 : inset ? 7 : 10;
                    if (row instanceof Meter && prior instanceof Text && !plain && !inset) {
                        int divider = y;
                        draws.add(g -> {
                            g.setColor(theme.edge);
                            g.drawLine(pad, divider, width - pad, divider);
                        });
                        y += 10;
                    }
                }
                if (row instanceof Heading) heading((Heading) row);
                else if (row instanceof Text) text((Text) row);
                else if (row instanceof Rings) rings(((Rings) row).items);
                else meter((Meter) row);
                prior = row;
            }
            y += margin;
            if (!plain) {
                int h = y - top, w = paneWidth;
                int radius = inset ? 17 : pill && h <= 75 ? h / 2 : 24;
                draws.add(start, g -> theme.paint(g, 0, top, w, h, radius));
            }
        }

        private Color ink(Color original) {
            if (!plain) return theme.meter(original);
            return MINT.equals(original) ? theme.plainAccent : original;
        }

        private void label(String text, Font font, Color color, int x, int baseline) {
            draws.add(g -> {
                g.setFont(font);
                g.setColor(color);
                drawText(g, text, x, baseline, plain);
            });
        }

        private void lines(String text, Font font, Color color, int x, int height) {
            FontMetrics fm = measure.getFontMetrics(font);
            for (String line : wrap(fm, text, width - pad - x)) {
                label(line, font, color, x, y + fm.getAscent());
                y += Math.max(height, fm.getHeight());
            }
        }

        private void heading(Heading row) {
            int top = y;
            int size = plain || inset ? 0 : style.fontSize * 3;
            int x = pad + (size == 0 ? 0 : size + 9);
            Font context = style.small.deriveFont((float) Math.max(9, style.small.getSize() - 1));
            lines(row.context, context, ink(MINT), x, 0);
            y += 2;
            Font title = inset || plain ? style.title : style.title.deriveFont(style.title.getSize2D() + 1);
            lines(row.title, title, ink(TEXT), x, 0);
            if (size > 0) {
                y = Math.max(y, top + size);
                int at = top + (y - top - size) / 2;
                draws.add(g -> {
                    g.setColor(new Color(255, 255, 255, theme == GlassTheme.PEARL ? 180 : 32));
                    g.fillOval(pad, at, size, size);
                    g.setColor(new Color(255, 255, 255, 98));
                    g.drawOval(pad, at, size, size);
                    int offset = size / 6;
                    row.glyph.draw(g, pad + offset, at + offset, size - offset * 2, theme.accent);
                });
            }
        }

        private void text(Text row) {
            int x = pad;
            if (row.glyph != null && !plain) {
                int size = style.fontSize, top = y + 1;
                draws.add(g -> row.glyph.draw(g, pad, top, size, theme.accent));
                x += size + 6;
            }
            lines(row.text, row.font, ink(row.color), x, row.lineHeight);
        }

        private void meter(Meter meter) {
            boolean balance = meter.shortLabel != null;
            boolean ring = !plain && !inset && theme == GlassTheme.PRISM && meter.glyph != Glyph.SPARK;
            boolean bar = !plain && !ring && (!balance || !inset && theme == GlassTheme.PEARL);
            boolean status = balance && meter.known && !plain && !bar && !ring;
            int size = plain ? 0 : ring ? style.fontSize + 9 : meter.glyph != null ? style.fontSize + 1 : 0;
            int left = pad + (size == 0 ? 0 : size + 5);
            int right = width - pad - (status ? style.fontSize + 3 : 0);
            int space = right - left;
            Font font = !inset && !plain ? style.body.deriveFont(style.body.getSize2D() - 1) : style.small;
            FontMetrics fm = measure.getFontMetrics(font);
            int height = fm.getHeight();
            int top = y, baseline = top + fm.getAscent() + Math.max(0, (size - height) / 2);
            boolean stack = fm.stringWidth(meter.label) + fm.stringWidth(meter.value) + 5 > space;
            Color tint = ink(meter.color);
            Color valueColor = balance && !plain ? meter.fraction >= 1 ? theme.text : theme.gold : tint;
            for (String line : wrap(fm, meter.label, space)) {
                label(line, font, ink(TEXT), left, baseline);
                if (stack) baseline += height;
            }
            for (String line : wrap(fm, meter.value, space)) {
                label(line, font, valueColor, right - fm.stringWidth(line), baseline);
                baseline += height;
            }
            y = Math.max(top + size, baseline - height + fm.getDescent());
            int center = (y + top) / 2;
            if (ring) draws.add(g -> theme.ring(g, pad, center - size / 2, size, meter.fraction, tint));
            else if (size > 0) draws.add(g -> meter.glyph.draw(g, pad, center - size / 2, size, tint));
            if (status) {
                Glyph symbol = meter.fraction >= 1 ? Glyph.TICK : Glyph.CLOCK;
                Color color = meter.fraction >= 1 ? theme.accent : theme.gold;
                draws.add(g -> symbol.draw(g, right + 3, center - style.fontSize / 2, style.fontSize, color));
            }
            if (bar) {
                int track = y + 5;
                draws.add(g -> {
                    g.setColor(theme.edge);
                    g.fillRoundRect(pad, track, inner, 5, 5, 5);
                    g.setPaint(new GradientPaint(pad, track, tint.brighter(), pad + inner, track, tint));
                    g.fillRoundRect(pad, track, (int) Math.round(inner * meter.fraction), 5, 5, 5);
                });
                y += 10;
            }
        }

        private void rings(List<Meter> items) {
            int cell = inner / items.size();
            int size = Math.min(cell - 8, style.fontSize * 3);
            int top = y;
            Font font = style.small.deriveFont(Font.PLAIN);
            FontMetrics fm = measure.getFontMetrics(font);
            for (int i = 0; i < items.size(); i++) {
                Meter meter = items.get(i);
                int middle = pad + i * cell + cell / 2;
                Color tint = ink(meter.color);
                draws.add(g -> {
                    theme.ring(g, middle - size / 2, top, size, meter.fraction, tint);
                    int icon = size / 2;
                    if (meter.known) {
                        meter.glyph.draw(g, middle - icon / 2, top + (size - icon) / 2, icon, tint);
                    } else {
                        g.setColor(theme.muted);
                        g.fillRoundRect(middle - icon / 3, top + size / 2 - 1, 2 * icon / 3, 2, 2, 2);
                    }
                });
                label(meter.shortLabel, font, theme.text, middle - fm.stringWidth(meter.shortLabel) / 2,
                    top + size + 4 + fm.getAscent());
            }
            y += size + 4 + fm.getHeight();
        }

        BufferedImage image() {
            if (y == 0) return null;
            BufferedImage result = new BufferedImage(width, y, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = result.createGraphics();
            try {
                prepare(g);
                for (Consumer<Graphics2D> draw : draws) draw.accept(g);
            } finally { g.dispose(); }
            return result;
        }
    }

    public static List<String> wrap(FontMetrics fm, String text, int width) {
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
}
