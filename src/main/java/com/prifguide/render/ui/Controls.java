package com.prifguide.render.ui;

import java.awt.*;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.*;
import static com.prifguide.render.ui.Theme.*;

/** Styled Swing controls. The caller owns state and supplies the actions. */
public final class Controls {
    private static final Color SELECTED = new Color(0x214641);
    private static final Icon EMPTY = checkboxIcon(false), FINISHED = checkboxIcon(true);

    private Controls() {}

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
        l.setPreferredSize(new Dimension(width, 22));
        return l;
    }

    public static JButton button(String label, boolean accent, Runnable action) {
        JButton b = new JButton(label) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = copy(graphics);
                try {
                    boolean hover = isEnabled() && getModel().isRollover();
                    g.setColor(hover ? getBackground().brighter() : getBackground());
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                    g.setColor(isEnabled() ? getForeground() : SOFT.darker());
                    g.setFont(getFont());
                    FontMetrics fm = g.getFontMetrics();
                    int x = getHorizontalAlignment() == LEFT ? 3 : (getWidth() - fm.stringWidth(getText())) / 2;
                    g.drawString(getText(), x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    if (hasFocus()) g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 5, 5);
                } finally { g.dispose(); }
            }
        };
        b.setBorder(null);
        b.setRolloverEnabled(true);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBackground(accent ? MINT : PANEL);
        b.setForeground(accent ? INK : TEXT);
        b.setFont(label.length() == 1 ? TITLE : SMALL);
        b.setPreferredSize(new Dimension(30, 27));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    public static JPanel choices(int selected, String suffix, IntConsumer action, int... values) {
        JPanel choices = row();
        for (int value : values)
            choices.add(button(value + suffix, value == selected, () -> action.accept(value)));
        return choices;
    }

    public static JButton toggle(int width, String label, boolean checked, Runnable action) {
        JButton setting = button((checked ? "  ✓    " : "  □    ") + label, false, action);
        setting.setHorizontalAlignment(SwingConstants.LEFT);
        setting.setForeground(checked ? MINT : SOFT);
        setting.setFont(BODY);
        setting.setPreferredSize(new Dimension(width, 28));
        return setting;
    }

    public static JPanel slider(int width, String label, int min, int max, int initial, String suffix, IntConsumer action) {
        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(width, 30));
        JLabel name = new JLabel("  " + label);
        name.setFont(SMALL);
        name.setForeground(TEXT);
        JLabel value = new JLabel(initial + suffix);
        value.setFont(SMALL);
        value.setForeground(MINT);
        JSlider slider = new JSlider(min, max, initial);
        slider.setOpaque(false);
        slider.setForeground(MINT);
        name.setLabelFor(slider);
        slider.getAccessibleContext().setAccessibleName(label);
        slider.addChangeListener(e -> {
            value.setText(slider.getValue() + suffix);
            if (!slider.getValueIsAdjusting()) action.accept(slider.getValue());
        });
        panel.add(name, BorderLayout.WEST);
        panel.add(slider, BorderLayout.CENTER);
        panel.add(value, BorderLayout.EAST);
        return panel;
    }

    public static JPanel checkItem(String id, String label, boolean completed, boolean selected,
                                   Consumer<Boolean> onCheck, Runnable onSelect) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(selected ? SELECTED : PANEL);
        JCheckBox box = new JCheckBox();
        box.setActionCommand(id);
        box.setIcon(EMPTY);
        box.setSelectedIcon(FINISHED);
        box.setSelected(completed);
        box.setOpaque(false);
        box.setBorder(null);
        box.setHorizontalAlignment(SwingConstants.CENTER);
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        box.setPreferredSize(new Dimension(26, 26));
        box.getAccessibleContext().setAccessibleName(label);
        box.setToolTipText((completed ? "Mark unfinished — " : "Mark finished — ") + label);
        box.addActionListener(e -> onCheck.accept(box.isSelected()));
        item.add(box, BorderLayout.WEST);
        JButton title = button(label, false, onSelect);
        title.setBackground(item.getBackground());
        title.setForeground(selected ? MINT : completed ? SOFT : TEXT);
        title.setHorizontalAlignment(SwingConstants.LEFT);
        title.setToolTipText(label);
        title.setFont(BODY.deriveFont(12f));
        item.add(title);
        return item;
    }

    private static Icon checkboxIcon(boolean finished) {
        return new Icon() {
            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
            @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
                Graphics2D g = copy(graphics);
                try {
                    g.translate(x, y);
                    g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.setColor(finished || ((JCheckBox) c).getModel().isRollover() ? MINT : SOFT);
                    if (finished) {
                        g.fillRoundRect(0, 0, 16, 16, 5, 5);
                        g.setColor(INK);
                        g.drawPolyline(new int[]{4, 7, 12}, new int[]{8, 11, 5}, 3);
                    } else g.drawRoundRect(1, 1, 13, 13, 5, 5);
                } finally { g.dispose(); }
            }
        };
    }
}
