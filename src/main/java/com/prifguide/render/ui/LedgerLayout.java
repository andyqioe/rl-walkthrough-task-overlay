package com.prifguide.render.ui;

import com.prifguide.render.ui.CardRow.Heading;
import com.prifguide.render.ui.CardRow.Item;
import com.prifguide.render.ui.CardRow.Meter;
import com.prifguide.render.ui.CardRow.Text;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import static com.prifguide.render.ui.Theme.*;

/** Compact, baseline-aligned HUD. Measure the complete card before allocating its background. */
final class LedgerLayout {
    private static final Color PAPER = new Color(0xf7fffd), MUTED = new Color(0xb5ccc9);
    private static final Color ACCENT = new Color(0x78f5d0), AMBER = new Color(0xffd386);
    private static final int PAD = 13;

    private final Graphics2D measure;
    private final List<Consumer<Graphics2D>> draws = new ArrayList<>();
    private final OverlayStyle style;
    private final int width, size;
    private int y;

    LedgerLayout(Graphics2D measure, int width, OverlayStyle style) {
        this.measure = measure;
        this.width = width;
        this.style = style;
        size = style.fontSize;
    }

    BufferedImage paint(List<CardRow> rows) {
        Text title = (Text) rows.get(0);
        y = size + 9;
        lines(title.text, title.font, AMBER, PAD, width - 2 * PAD, title.lineHeight, true);
        CardRow last = title;
        for (int i = 1; i < rows.size(); i++) {
            CardRow row = rows.get(i);
            if (row instanceof Heading) section((Heading) row, last instanceof Item);
            else if (row instanceof Item) item((Item) row, last instanceof Heading);
            else if (row instanceof Meter) meter((Meter) row, last == title);
            else text((Text) row, last == title);
            last = row;
        }
        int height = y + size + (last instanceof Item ? 3 : 2);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            prepare(g);
            g.setPaint(new GradientPaint(0, 0, new Color(0xf6102629, true), width, height, new Color(0xf0142c2d, true)));
            g.fillRoundRect(0, 0, width, height, 17, 17);
            g.setColor(new Color(255, 255, 255, 34));
            g.drawRoundRect(0, 0, width - 1, height - 1, 17, 17);
            g.setColor(ACCENT);
            g.fillRoundRect(0, 10, 3, height - 20, 3, 3);
            for (Consumer<Graphics2D> draw : draws) draw.accept(g);
        } finally { g.dispose(); }
        return image;
    }

    private void text(Text row, boolean first) {
        y += first ? size + (row.glyph == null ? 8 : 10) : row.lineHeight + 3;
        int x = PAD;
        if (row.glyph != null) {
            int top = y - size;
            draws.add(g -> row.glyph.draw(g, PAD, top, size + 3, ACCENT));
            x += size + 8;
        }
        Color color = TEXT.equals(row.color) ? PAPER : MINT.equals(row.color) ? ACCENT : row.color;
        lines(row.text, row.font, color, x, width - 11 - x, row.lineHeight, false);
    }

    private void meter(Meter row, boolean first) {
        y += size + (first ? 10 : 7);
        int x = PAD;
        Color color = MINT.equals(row.color) ? ACCENT : GOLD.equals(row.color) ? AMBER : row.color;
        if (row.glyph != null) {
            int top = y - size;
            draws.add(g -> row.glyph.draw(g, PAD, top, size + 3, color));
            x += size + 8;
        }
        Font font = style.body;
        FontMetrics fm = measure.getFontMetrics(font);
        int space = width - 12 - x;
        if (fm.stringWidth(row.label) + fm.stringWidth(row.value) + 5 > space && size > OverlayStyle.MIN_SIZE) {
            Font compact = font.deriveFont(size - 1f);
            FontMetrics smaller = measure.getFontMetrics(compact);
            if (smaller.stringWidth(row.label) + smaller.stringWidth(row.value) + 5 <= space) {
                font = compact;
                fm = smaller;
            }
        }
        int right = width - 12 - fm.stringWidth(row.value);
        lines(row.label, font, PAPER, x, space, size + 4, false);
        if (x + fm.stringWidth(row.label) + 5 > right) y += size + 4;
        label(row.value, font, color, right, y, false);
    }

    private void section(Heading row, boolean afterItem) {
        y += size + (afterItem ? 17 : 16);
        int divider = y - size - 4;
        draws.add(g -> {
            g.setColor(new Color(255, 255, 255, 38));
            g.drawLine(PAD + 1, divider, width - PAD - 1, divider);
        });
        label(row.title, style.small, MUTED, PAD + 1, y, false);
        label(row.context, style.small, MUTED, width - PAD - measure.getFontMetrics(style.small).stringWidth(row.context), y, false);
    }

    private void item(Item row, boolean first) {
        y += size + (first ? 14 : 10);
        int baseline = y;
        int center = y - (size + 2) / 3;
        int x = PAD;
        if (row.icon != null) {
            draws.add(g -> g.drawImage(row.icon, PAD, center - row.icon.getHeight() / 2, null));
            x += size + 12;
        }
        int right = width - PAD - measure.getFontMetrics(style.body).stringWidth(row.status);
        int mark = right - size - 5;
        Color color = row.mark == Item.Mark.TICK ? ACCENT : row.mark == Item.Mark.CIRCLE ? AMBER : MUTED;
        lines(row.name, style.body, row.mark == Item.Mark.TICK ? new Color(0xd7e6e4) : PAPER,
            x, mark - x - 4, size + 4, false);
        draws.add(g -> {
            g.setColor(color);
            int diameter = size - 5;
            if (row.mark == Item.Mark.TICK) Glyph.TICK.draw(g, mark - 1, center - size / 2, size + 1, color);
            else if (row.mark == Item.Mark.CIRCLE) {
                g.setStroke(new BasicStroke(1.6f));
                g.drawOval(mark + 2, center - diameter / 2, diameter, diameter);
            } else g.fillOval(mark + 4, center - 2, 4, 4);
        });
        label(row.status, style.body, color, right, baseline, false);
    }

    /** Reserve at most two lines per field. The sidebar retains the complete helper text. */
    private void lines(String text, Font font, Color color, int x, int available, int spacing, boolean title) {
        FontMetrics fm = measure.getFontMetrics(font);
        List<String> lines = CardRenderer.wrap(fm, text, available);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            String line = lines.get(i);
            if (i > 0) y += spacing;
            if (fm.stringWidth(line) > available || i == 1 && lines.size() > 2) {
                String dots = font.canDisplay('…') ? "…" : "...";
                while (!line.isEmpty() && fm.stringWidth(line + dots) > available) {
                    int space = line.lastIndexOf(' ');
                    line = line.substring(0, space > 0 ? space : line.offsetByCodePoints(line.length(), -1));
                }
                line = line.stripTrailing() + dots;
            }
            label(line, font, color, x, y, title);
        }
    }

    private void label(String text, Font font, Color color, int x, int baseline, boolean title) {
        draws.add(g -> {
            g.setFont(font);
            if (title) {
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
                g.setColor(Color.BLACK);
                g.drawString(text, x + 1, baseline + 1);
            }
            g.setColor(color);
            g.drawString(text, x, baseline);
            if (title) g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        });
    }
}
