package com.prifguide.render.ui;

import com.prifguide.render.ui.CardRow.Meter;
import com.prifguide.render.ui.CardRow.Text;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import static com.prifguide.render.ui.Theme.*;

/** One fixed-width surface, owned by its drawing thread. Empty content clears the image. */
public final class CardRenderer {
    private static final int PAD = 11;
    private final BufferedImage metrics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    private final int width;
    private final Color background;
    private List<CardRow> previous = List.of();
    private BufferedImage image;

    public CardRenderer(int width, Color background) {
        if (width <= 2 * PAD) throw new IllegalArgumentException("Card too narrow for padding");
        this.width = width;
        this.background = background;
    }

    public BufferedImage render(List<? extends CardRow> rows) {
        if (!previous.equals(rows)) {
            List<CardRow> snapshot = List.copyOf(rows);
            image = snapshot.isEmpty() ? null : paint(snapshot);
            previous = snapshot;
        }
        return image;
    }

    private BufferedImage paint(List<CardRow> rows) {
        // Measure once and keep the exact line breaks and baselines for the final image.
        List<Consumer<Graphics2D>> draws = new ArrayList<>(rows.size());
        Graphics2D measure = metrics.createGraphics();
        int y = 10;
        try {
            prepare(measure);
            for (CardRow row : rows) {
                if (row instanceof Text) {
                    Text text = (Text) row;
                    FontMetrics fm = measure.getFontMetrics(text.font);
                    List<String> lines = wrap(fm, text.text, width - PAD * 2);
                    int baseline = y + fm.getAscent();
                    draws.add(g -> paragraph(g, baseline, text, lines));
                    y += lines.size() * text.lineHeight + 4;
                } else {
                    Meter meter = (Meter) row;
                    FontMetrics fm = measure.getFontMetrics(SMALL);
                    int valueWidth = fm.stringWidth(meter.value);
                    int labelY = y + 13;
                    if (valueWidth + fm.stringWidth(meter.label) + 5 > width - 2 * PAD) y += 14;
                    int valueY = y + 13;
                    draws.add(g -> meter(g, meter, labelY, valueY, valueWidth));
                    y += 28;
                }
            }
        } finally { measure.dispose(); }

        int height = y + 5;
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        try {
            prepare(g);
            g.setColor(background);
            g.fillRoundRect(0, 0, width, height, 12, 12);
            g.setColor(EDGE);
            g.drawRoundRect(0, 0, width - 1, height - 1, 12, 12);
            for (Consumer<Graphics2D> draw : draws) draw.accept(g);
        } finally { g.dispose(); }
        return result;
    }

    private static void paragraph(Graphics2D g, int baseline, Text row, List<String> lines) {
        g.setFont(row.font);
        g.setColor(row.color);
        for (String line : lines) {
            g.drawString(line, PAD, baseline);
            baseline += row.lineHeight;
        }
    }

    private void meter(Graphics2D g, Meter meter, int labelY, int valueY, int valueWidth) {
        int inner = width - PAD * 2;
        g.setFont(SMALL);
        g.setColor(TEXT);
        g.drawString(meter.label, PAD, labelY);
        g.setColor(meter.color);
        g.drawString(meter.value, width - PAD - valueWidth, valueY);
        g.setColor(EDGE);
        g.fillRoundRect(PAD, valueY + 5, inner, 4, 4, 4);
        g.setColor(meter.color);
        g.fillRoundRect(PAD, valueY + 5, (int) Math.round(inner * meter.fraction), 4, 4, 4);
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
