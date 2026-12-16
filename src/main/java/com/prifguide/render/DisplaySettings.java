package com.prifguide.render;

import com.prifguide.render.ui.GlassTheme;
import com.prifguide.render.ui.OverlayStyle;
import java.util.EnumSet;
import java.util.Set;

/** One profile's display choices, safe to pass between Swing and the client thread. */
public final class DisplaySettings {
    public static final DisplaySettings DEFAULT = new DisplaySettings(EnumSet.allOf(Display.class), OverlayStyle.DEFAULT);
    public final Set<Display> visible;
    public final OverlayStyle style;

    public DisplaySettings(Set<Display> visible, OverlayStyle style) {
        this.visible = Set.copyOf(visible);
        this.style = style;
    }

    public static DisplaySettings read(String hidden, String textOnly, String fontSize) {
        return read(hidden, textOnly, fontSize, null);
    }

    public static DisplaySettings read(String hidden, String textOnly, String fontSize, String themeName) {
        int size = OverlayStyle.DEFAULT.fontSize;
        if (fontSize != null) {
            try { size = Integer.parseInt(fontSize); }
            catch (NumberFormatException ignored) { /* Keep the default for a malformed profile value. */ }
        }
        OverlayStyle style = new OverlayStyle(Boolean.parseBoolean(textOnly), size);
        for (GlassTheme theme : GlassTheme.values()) {
            if (theme.name().equalsIgnoreCase(themeName)) style = style.withTheme(theme);
        }
        return new DisplaySettings(Display.read(hidden), style);
    }

    DisplaySettings toggle(Display item) {
        EnumSet<Display> next = EnumSet.noneOf(Display.class);
        next.addAll(visible);
        if (!next.remove(item)) next.add(item);
        return new DisplaySettings(next, style);
    }
}
