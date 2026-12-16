package com.prifguide.render.ui;

import java.awt.*;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.*;
import static com.prifguide.render.ui.Theme.*;

/** Swing component factory. Each panel owns its palette and its checklist icons. */
public final class Controls {
    private final GlassTheme theme;
    private final Icon empty, current, finished;

    public Controls(GlassTheme theme) {
        this.theme = theme;
        empty = checkboxIcon(false, false);
        current = checkboxIcon(false, true);
        finished = checkboxIcon(true, false);
    }

    public static JPanel row(JComponent... children) {
        JPanel p = new JPanel(new GridLayout(1, 0, 3, 0));
        p.setOpaque(false);
        for (JComponent child : children) p.add(child);
        return p;
    }

    public static JLabel caption(int width, String text, Color color) {
        JLabel l = new JLabel("  " + text);
        l.setFont(SMALL);
        l.setForeground(color);
        l.setPreferredSize(new Dimension(width, 23));
        return l;
    }

    public JButton button(String label, boolean accent, Runnable action) {
        return new GlassButton(label, accent, action);
    }

    private final class GlassButton extends JButton {
        private boolean flat, toggle;
        private String detail;
        private GlassTheme swatch;

        GlassButton(String label, boolean accent, Runnable action) {
            super(label);
            setSelected(accent);
            setBorder(null);
            setRolloverEnabled(true);
            setContentAreaFilled(false);
            setOpaque(false);
            setFont(label.length() == 1 ? TITLE : SMALL);
            setForeground(theme.text);
            setPreferredSize(new Dimension(31, 31));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> action.run());
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = copy(graphics);
            try {
                int w = getWidth(), h = getHeight();
                boolean accent = isSelected() && !toggle;
                boolean hover = isEnabled() && getModel().isRollover();
                Color fill = accent ? theme.accent : theme.surface;
                if (!flat || hover) {
                    g.setColor(fill);
                    g.fillRoundRect(0, 0, w, h, h, h);
                    g.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, hover ? 86 : 42),
                        0, h, new Color(255, 255, 255, 0)));
                    g.fillRoundRect(0, 0, w, h, h, h);
                    g.setColor(new Color(255, 255, 255, 72));
                    g.drawRoundRect(0, 0, w - 1, h - 1, h - 1, h - 1);
                }
                if (hasFocus()) {
                    g.setColor(accent ? theme.onAccent : theme.accent);
                    g.drawRoundRect(2, 2, w - 5, h - 5, h - 5, h - 5);
                }
                if (getModel().isPressed()) g.translate(0, 1);
                int left = getHorizontalAlignment() == LEFT ? 7 : 3;
                int right = left;
                if (swatch != null) {
                    swatch.paint(g, 6, (h - 14) / 2, 14, 14, 7);
                    left = 22;
                }
                if (toggle) {
                    g.setColor(isSelected() ? theme.accent : theme.edge);
                    g.fillRoundRect(w - 38, (h - 19) / 2, 32, 19, 19, 19);
                    g.setColor(isSelected() ? theme.onAccent : theme.text);
                    g.fillOval(w - (isSelected() ? 23 : 36), (h - 15) / 2, 15, 15);
                    right = 42;
                }
                if (detail != null) {
                    g.setFont(SMALL.deriveFont(10f));
                    g.setColor(theme.accent);
                    g.drawString(detail, left, 14);
                }
                g.setColor(!isEnabled() ? theme.muted : accent ? theme.onAccent : getForeground());
                String label = toggle ? getAccessibleContext().getAccessibleName() : getText();
                fitText(g, label, getFont(), left, w - left - right, detail == null ? h / 2 : h / 2 + 7,
                    getHorizontalAlignment() != LEFT);
            } finally { g.dispose(); }
        }
    }

    /** Preserve long task names when RuneLite reserves space for the scrollbar. */
    public static void fitText(Graphics2D g, String label, Font font, int x, int width, int center, boolean centered) {
        FontMetrics fm = g.getFontMetrics(font);
        int length = fm.stringWidth(label);
        if (length > width && width > 0) {
            font = font.deriveFont(font.getSize2D() * width / length);
            fm = g.getFontMetrics(font);
        }
        g.setFont(font);
        if (centered) x += (width - fm.stringWidth(label)) / 2;
        g.drawString(label, x, center + (fm.getAscent() - fm.getDescent()) / 2);
    }

    public JPanel themes(Consumer<GlassTheme> change) {
        JPanel choices = row();
        for (GlassTheme option : GlassTheme.values()) {
            GlassButton b = new GlassButton(option.label, option == theme, () -> change.accept(option));
            b.setName(option.label);
            b.setToolTipText("Use " + option.label + " for the sidebar and game overlays");
            b.swatch = option;
            choices.add(b);
        }
        return choices;
    }

    public JPanel choices(int selected, String suffix, IntConsumer action, int... values) {
        JPanel choices = row();
        for (int value : values)
            choices.add(button(value + suffix, value == selected, () -> action.accept(value)));
        return choices;
    }

    public JButton toggle(int width, String label, boolean checked, Runnable action) {
        GlassButton setting = new GlassButton((checked ? "✓   " : "□   ") + label, checked, action);
        setting.getAccessibleContext().setAccessibleName(label);
        setting.toggle = true;
        setting.flat = true;
        setting.setHorizontalAlignment(SwingConstants.LEFT);
        setting.setFont(BODY);
        setting.setPreferredSize(new Dimension(width, 30));
        return setting;
    }

    public JPanel slider(int width, String label, int min, int max, int initial, String suffix, IntConsumer action) {
        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(width, 30));
        JLabel name = new JLabel("  " + label);
        name.setFont(BODY);
        name.setForeground(theme.text);
        JLabel value = new JLabel(initial + suffix + "  ");
        value.setFont(SMALL);
        value.setForeground(theme.accent);
        JSlider slider = new JSlider(min, max, initial);
        slider.setOpaque(false);
        slider.setForeground(theme.accent);
        name.setLabelFor(slider);
        slider.getAccessibleContext().setAccessibleName(label);
        slider.addChangeListener(e -> {
            value.setText(slider.getValue() + suffix + "  ");
            if (!slider.getValueIsAdjusting()) action.accept(slider.getValue());
        });
        panel.add(name, BorderLayout.WEST);
        panel.add(slider, BorderLayout.CENTER);
        panel.add(value, BorderLayout.EAST);
        return panel;
    }

    public JPanel checkItem(String id, String label, String tooltip, boolean completed, int currentStep,
                            Consumer<Boolean> onCheck, Runnable onSelect) {
        boolean selected = currentStep > 0;
        JPanel item = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = copy(graphics);
                try {
                    int w = getWidth(), h = getHeight();
                    if (theme == GlassTheme.PRISM) {
                        g.setColor(theme.edge);
                        g.drawLine(15, 0, 15, h);
                    }
                    if (selected) {
                        g.setColor(theme.selected);
                        g.fillRoundRect(0, 0, w, h, 24, 24);
                        g.setColor(theme.edge);
                        g.drawRoundRect(0, 0, w - 1, h - 1, 24, 24);
                    }
                } finally { g.dispose(); }
            }
        };
        item.setOpaque(false);
        JCheckBox box = new JCheckBox();
        box.setActionCommand(id);
        box.setIcon(selected ? current : empty);
        box.setSelectedIcon(finished);
        box.setSelected(completed);
        box.setOpaque(false);
        box.setBorder(null);
        box.setHorizontalAlignment(SwingConstants.CENTER);
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        box.setPreferredSize(new Dimension(30, 30));
        box.getAccessibleContext().setAccessibleName(label);
        box.setToolTipText((completed ? "Mark unfinished — " : "Mark finished — ") + label);
        box.addActionListener(e -> onCheck.accept(box.isSelected()));
        item.add(box, BorderLayout.WEST);
        GlassButton title = new GlassButton(label, false, onSelect);
        title.flat = true;
        if (selected) {
            title.detail = "STEP " + currentStep + (completed ? "  ·  DONE" : "");
            title.setPreferredSize(new Dimension(30, 44));
        }
        title.setForeground(completed && !selected ? theme.muted : theme.text);
        title.setHorizontalAlignment(SwingConstants.LEFT);
        title.setToolTipText(tooltip);
        title.setFont(BODY.deriveFont(selected ? Font.BOLD : Font.PLAIN, 12f));
        item.add(title);
        return item;
    }

    private Icon checkboxIcon(boolean checked, boolean selected) {
        return new Icon() {
            @Override public int getIconWidth() { return 18; }
            @Override public int getIconHeight() { return 18; }
            @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
                Graphics2D g = copy(graphics);
                try {
                    g.translate(x, y);
                    g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.setColor(checked ? theme.accent : selected ? theme.selected : theme.base);
                    g.fillOval(1, 1, 16, 16);
                    g.setColor(checked || selected || ((JCheckBox) c).getModel().isRollover() ? theme.accent : theme.muted);
                    g.drawOval(1, 1, 16, 16);
                    if (checked) {
                        g.setColor(theme.onAccent);
                        g.drawPolyline(new int[]{5, 8, 13}, new int[]{9, 12, 6}, 3);
                    } else if (selected) g.fillOval(5, 5, 8, 8);
                } finally { g.dispose(); }
            }
        };
    }
}
