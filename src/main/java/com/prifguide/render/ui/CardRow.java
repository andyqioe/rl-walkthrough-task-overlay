package com.prifguide.render.ui;

import java.awt.Color;
import java.awt.Font;
import java.util.Objects;

/** Immutable display values. Equal rows can reuse the same rendered pixels. */
public abstract class CardRow {
    private CardRow() {}

    public static final class Text extends CardRow {
        final String text;
        final Font font;
        final Color color;
        final int lineHeight;

        public Text(String text, Font font, Color color, int lineHeight) {
            this.text = Objects.requireNonNull(text);
            this.font = font;
            this.color = color;
            this.lineHeight = lineHeight;
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Text)) return false;
            Text row = (Text) other;
            return lineHeight == row.lineHeight && text.equals(row.text) && font.equals(row.font) && color.equals(row.color);
        }

        @Override public int hashCode() { return Objects.hash(text, font, color, lineHeight); }
    }

    public static final class Meter extends CardRow {
        final Color color;
        public final String label, value;
        public final double fraction;

        public Meter(Color color, String label, String value, long amount, long goal) {
            if (goal <= 0) throw new IllegalArgumentException("Expected a positive meter target");
            this.color = color;
            this.label = label;
            this.value = value;
            fraction = Math.max(0, Math.min(1, (double) amount / goal));
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Meter)) return false;
            Meter row = (Meter) other;
            return fraction == row.fraction && label.equals(row.label) && value.equals(row.value) && color.equals(row.color);
        }

        @Override public int hashCode() { return Objects.hash(color, label, value, fraction); }
    }
}
