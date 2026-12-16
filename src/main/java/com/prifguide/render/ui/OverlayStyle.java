package com.prifguide.render.ui;

import java.awt.Font;
import java.util.Objects;

/** Immutable overlay typography shared by the guide and its destination label. */
public final class OverlayStyle {
    public static final int MIN_SIZE = 11, MAX_SIZE = 20;
    public static final OverlayStyle DEFAULT = new OverlayStyle(false, Theme.BODY.getSize());

    public final boolean textOnly;
    public final int fontSize;
    public final GlassTheme theme;
    public final Font body, title, small;

    public OverlayStyle(boolean textOnly, int fontSize) {
        this(textOnly, fontSize, GlassTheme.TIDE);
    }

    private OverlayStyle(boolean textOnly, int fontSize, GlassTheme theme) {
        this.theme = Objects.requireNonNull(theme);
        this.textOnly = textOnly;
        this.fontSize = fontSize >= MIN_SIZE && fontSize <= MAX_SIZE ? fontSize : Theme.BODY.getSize();
        int delta = this.fontSize - Theme.BODY.getSize();
        body = Theme.BODY.deriveFont((float) this.fontSize);
        title = Theme.TITLE.deriveFont(Theme.TITLE.getSize2D() + delta);
        small = Theme.SMALL.deriveFont(Theme.SMALL.getSize2D() + delta);
    }

    public OverlayStyle withTheme(GlassTheme next) {
        return theme == next ? this : new OverlayStyle(textOnly, fontSize, next);
    }

    public OverlayStyle withFontSize(int size) { return new OverlayStyle(textOnly, size, theme); }
    public OverlayStyle withTextOnly(boolean plain) { return new OverlayStyle(plain, fontSize, theme); }

    @Override public boolean equals(Object other) {
        if (!(other instanceof OverlayStyle)) return false;
        OverlayStyle style = (OverlayStyle) other;
        return theme == style.theme && textOnly == style.textOnly && fontSize == style.fontSize;
    }

    @Override public int hashCode() { return Objects.hash(theme, fontSize, textOnly); }
}
