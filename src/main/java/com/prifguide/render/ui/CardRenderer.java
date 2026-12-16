package com.prifguide.render.ui;

import com.prifguide.render.ui.CardRow.Meter;
import com.prifguide.render.ui.CardRow.Text;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import static com.prifguide.render.ui.Theme.*;

/** One surface, owned by its drawing thread. Empty content clears the image. */
public final class CardRenderer {
    private static final int PAD = 11;
    private final BufferedImage metrics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    private final int baseWidth;
    private final Color background;
    private OverlayStyle previousStyle = OverlayStyle.DEFAULT;
    private List<CardRow> previous = List.of();
    private BufferedImage image;

    public CardRenderer(int width, Color background) {
        if (width <= 2 * PAD) throw new IllegalArgumentException("Card too narrow for padding");
        this.baseWidth = width;
        this.background = background;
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
        // Allow larger type more room without narrowing the card for small fonts.
        int width = Math.max(baseWidth, baseWidth * style.fontSize / BODY.getSize());
        int inner = width - 2 * PAD;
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
                    List<String> lines = wrap(fm, text.text, inner);
                    int height = Math.max(text.lineHeight, fm.getHeight());
                    for (String line : lines) {
                        draws.add(label(line, text.font, text.color, PAD, y + fm.getAscent(), style.textOnly));
                        y += height;
                    }
                    y += 4;
                } else {
                    y = meter(draws, (Meter) row, measure.getFontMetrics(style.small), style, inner, y);
                }
            }
        } finally { measure.dispose(); }

        int height = y + 5;
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        try {
            prepare(g);
            if (!style.textOnly) {
                g.setColor(background);
                g.fillRoundRect(0, 0, width, height, 12, 12);
                g.setColor(EDGE);
                g.drawRoundRect(0, 0, width - 1, height - 1, 12, 12);
            }
            for (Consumer<Graphics2D> draw : draws) draw.accept(g);
        } finally { g.dispose(); }
        return result;
    }

    private static Consumer<Graphics2D> label(String text, Font font, Color color, int x, int y, boolean outlined) {
        return g -> {
            g.setFont(font);
            g.setColor(color);
            drawText(g, text, x, y, outlined);
        };
    }

    private static int meter(List<Consumer<Graphics2D>> draws, Meter meter, FontMetrics fm,
                             OverlayStyle style, int inner, int y) {
        int height = fm.getHeight();
        int baseline = y + fm.getAscent() + 2;
        boolean stack = fm.stringWidth(meter.label) + fm.stringWidth(meter.value) + 5 > inner;
        for (String line : wrap(fm, meter.label, inner)) {
            draws.add(label(line, style.small, TEXT, PAD, baseline, style.textOnly));
            if (stack) baseline += height;
        }
        for (String line : wrap(fm, meter.value, inner)) {
            int x = PAD + inner - fm.stringWidth(line);
            draws.add(label(line, style.small, meter.color, x, baseline, style.textOnly));
            baseline += height;
        }
        int bottom = baseline - height + fm.getDescent();
        if (style.textOnly) return bottom + 2;
        draws.add(g -> {
            g.setColor(EDGE);
            g.fillRoundRect(PAD, bottom + 2, inner, 4, 4, 4);
            g.setColor(meter.color);
            g.fillRoundRect(PAD, bottom + 2, (int) Math.round(inner * meter.fraction), 4, 4, 4);
        });
        return bottom + 12;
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
