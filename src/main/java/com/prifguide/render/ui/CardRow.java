package com.prifguide.render.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Objects;

/** Immutable display values. Equal rows can reuse the same rendered pixels. */
public abstract class CardRow {
    private CardRow() {}

    /** Start another independent pane. Empty sections take up no space. */
    public static final CardRow BREAK = new CardRow() {};

    public static final class Heading extends CardRow {
        final String context, title;
        final Glyph glyph;

        public Heading(String context, String title, Glyph glyph) {
            this.context = context;
            this.title = title;
            this.glyph = glyph;
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Heading)) return false;
            Heading row = (Heading) other;
            return context.equals(row.context) && title.equals(row.title) && glyph == row.glyph;
        }

        @Override public int hashCode() { return Objects.hash(context, title, glyph); }
    }

    public static final class Text extends CardRow {
        final String text;
        final Font font;
        final Color color;
        final int lineHeight;
        final Glyph glyph;

        public Text(String text, Font font, Color color, int lineHeight) {
            this(text, font, color, lineHeight, null);
        }

        public Text(String text, Font font, Color color, int lineHeight, Glyph glyph) {
            this.text = Objects.requireNonNull(text);
            this.font = font;
            this.color = color;
            this.lineHeight = lineHeight;
            this.glyph = glyph;
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Text)) return false;
            Text row = (Text) other;
            return glyph == row.glyph && lineHeight == row.lineHeight && text.equals(row.text)
                && font.equals(row.font) && color.equals(row.color);
        }

        @Override public int hashCode() { return Objects.hash(text, font, color, lineHeight, glyph); }
    }

    public static final class Meter extends CardRow {
        final Color color;
        public final String label, value;
        public final double fraction;
        public final boolean known;
        final Glyph glyph;
        public final String shortLabel;

        public Meter(Color color, String label, String value, long amount, long goal) {
            this(color, label, value, amount, goal, null, null);
        }

        /** A null reading means unavailable. Display it separately from a measured zero. */
        public Meter(Color color, String label, String value, Number amount, long goal, Glyph glyph, String shortLabel) {
            if (goal <= 0) throw new IllegalArgumentException("Expected a positive meter target");
            this.color = color;
            this.label = label;
            this.value = value;
            this.glyph = glyph;
            this.shortLabel = shortLabel;
            known = amount != null;
            fraction = known ? Math.max(0, Math.min(1, amount.doubleValue() / goal)) : 0;
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Meter)) return false;
            Meter row = (Meter) other;
            return known == row.known && fraction == row.fraction && label.equals(row.label) && value.equals(row.value)
                && color.equals(row.color) && glyph == row.glyph && Objects.equals(shortLabel, row.shortLabel);
        }

        @Override public int hashCode() { return Objects.hash(color, label, value, fraction, known, glyph, shortLabel); }
    }

    public static final class Rings extends CardRow {
        final List<Meter> items;

        public Rings(List<Meter> items) { this.items = List.copyOf(items); }

        @Override public boolean equals(Object other) {
            return other instanceof Rings && items.equals(((Rings) other).items);
        }

        @Override public int hashCode() { return items.hashCode(); }
    }

    /** A Ledger item. The stable sprite reference changes when a pending image becomes available. */
    public static final class Item extends CardRow {
        public enum Mark { TICK, CIRCLE, DOT }
        final String name, status;
        final Mark mark;
        final BufferedImage icon;

        public Item(String name, String status, Mark mark, BufferedImage icon) {
            this.name = name;
            this.status = status;
            this.mark = mark;
            this.icon = icon;
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Item)) return false;
            Item row = (Item) other;
            return name.equals(row.name) && status.equals(row.status) && mark == row.mark && icon == row.icon;
        }

        @Override public int hashCode() { return Objects.hash(name, status, mark, icon); }
    }
}
