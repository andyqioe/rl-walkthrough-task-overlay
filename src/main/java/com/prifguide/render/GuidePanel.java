package com.prifguide.render;

import com.prifguide.route.Journey;
import com.prifguide.route.Route;
import com.prifguide.route.Section;
import com.prifguide.route.Step;
import java.awt.*;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.*;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.LinkBrowser;
import static com.prifguide.render.ui.Theme.*;

public final class GuidePanel extends PluginPanel {
    private static final int WIDTH = GuideCard.SIDEBAR_WIDTH;
    private static final String[] TABS = {"Route", "Extras", "Display"};
    private static final Icon EMPTY = checkboxIcon(false), FINISHED = checkboxIcon(true);
    private final BiConsumer<String, Consumer<Journey>> edit;
    private final Consumer<Set<Display>> visibility;
    private final EnumSet<Display> show = EnumSet.noneOf(Display.class);
    private final JLabel card = new JLabel(), purse = new JLabel();
    private int tab;
    private boolean active, chaptersOpen;
    private String displayedProfile;
    private final GuideCard renderer = GuideCard.sidebar();
    private ImageIcon icon;
    private View view;
    private int stored = -1, coins = -1;

    public GuidePanel(Set<Display> initial, BiConsumer<String, Consumer<Journey>> edit, Consumer<Set<Display>> visibility) {
        this.edit = edit;
        this.visibility = visibility;
        show.addAll(initial);
        setBorder(BorderFactory.createEmptyBorder(4, 6, 8, 6));
        setBackground(INK);
        getScrollPane().getVerticalScrollBar().setUnitIncrement(20);
        getScrollPane().getViewport().setBackground(INK);
        getScrollPane().setBorder(null);
        purse.setToolTipText("Last Man Standing coffer and coins carried in your inventory");
        purse.setForeground(GOLD);
        purse.setFont(SMALL);
        purse.setHorizontalAlignment(SwingConstants.CENTER);
    }

    @Override public void onActivate() {
        active = true;
        rebuild();
    }

    @Override public void onDeactivate() {
        active = false;
    }

    public void setVisibility(Set<Display> visible) {
        if (show.equals(visible)) return;
        show.clear();
        show.addAll(visible);
        rebuild();
    }

    public void showView(String profileKey, View next) {
        displayedProfile = profileKey;
        View previous = view;
        view = next;
        if (!active || tab == 2 || previous == next) return;
        if (previous == null || next == null || next.selected != previous.selected || next.manual != previous.manual
            || !next.done.equals(previous.done) || next.target != previous.target
            || next.goldMillions != previous.goldMillions || next.later != previous.later
            || "kit".equals(next.selected.id) && !next.facts.kit.equals(previous.facts.kit)) {
            rebuild();
            if (previous != null && next != null && next.selected != previous.selected) top();
        } else {
            updateCard();
        }
    }

    private void updateCard() {
        Image image = renderer.render(view);
        if (icon == null || image != icon.getImage()) {
            icon = image == null ? null : new ImageIcon(image);
            card.setIcon(icon);
        }
        if (view != null && (stored != view.facts.stored || coins != view.facts.coins)) {
            stored = view.facts.stored;
            coins = view.facts.coins;
            purse.setText("LMS   " + View.number(stored) + "    •    Cash  " + View.number(coins));
        }
    }

    private void top() {
        SwingUtilities.invokeLater(() -> getScrollPane().getVerticalScrollBar().setValue(0));
    }

    private void switchTab(int index) {
        chaptersOpen = false;
        tab = index;
        rebuild();
        top();
    }

    private void rebuild() {
        if (!active) return;
        removeAll();
        add(new Header(chaptersOpen || view == null ? "UIM Walkthrough" : view.selected.group.chapterTitle()));
        JPanel tabs = row();
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            tabs.add(button(TABS[i], i == tab, () -> switchTab(index)));
        }
        add(tabs);
        if (tab == 2) {
            settings();
        } else if (view == null) {
            updateCard();
            add(caption("Log in to load your checklist", SOFT));
            if (show.contains(Display.LINKS)) link("Walkthrough on OSRS Wiki", Route.GUIDE);
        } else if (chaptersOpen) {
            chapterPicker();
        } else {
            if (tab == 0) {
                List<Step> chapter = Route.CHAPTERS.get(view.selected.group.chapter());
                add(button("Chapters    ·    " + count(chapter) + "    ▾", false, () -> {
                    chaptersOpen = true;
                    rebuild();
                    top();
                }));
            }
            updateCard();
            add(card);
            if (show.contains(Display.GP) && (!view.selected.group.optional || view.selected.id.equals("alternative")))
                add(purse);
            Step selected = view.selected;
            List<Step> activeList = Route.stepsFor(selected);
            boolean last = activeList.indexOf(selected) == activeList.size() - 1;
            JPanel controls = new JPanel(new BorderLayout(3, 0));
            controls.setOpaque(false);
            JButton back = button("‹", false, () -> change(j -> j.move(-1)));
            back.setEnabled(selected != activeList.get(0));
            back.setToolTipText("Previous step");
            JButton next = button("›", false, () -> change(j -> j.move(1)));
            next.setEnabled(!last);
            next.setToolTipText("Next step without checking");
            controls.add(back, BorderLayout.WEST);
            controls.add(next, BorderLayout.EAST);
            boolean done = view.done.contains(selected.id);
            JButton action = button(done ? "Mark unfinished" : last ? "Mark finished" : "Check and continue",
                true, () -> change(j -> {
                    if (done) j.setFinished(selected, false);
                    else j.checkAndAdvance(selected);
                }));
            controls.add(action, BorderLayout.CENTER);
            add(controls);
            if (view.manual) add(button("Resume automatic checks", false,
                () -> change(j -> j.resumeTracking(selected))));
            context(selected);
            checklist(tab == 0 ? Route.CHAPTERS.get(selected.group.chapter()) : Route.EXTRAS);
            if (show.contains(Display.LINKS)) link("Open the wiki chapter", Route.guideFor(selected));
        }
        revalidate();
        repaint();
    }

    private String count(List<Step> steps) {
        long finished = steps.stream().filter(s -> view.done.contains(s.id)).count();
        return finished + " / " + steps.size();
    }

    private void chapterPicker() {
        add(caption("CHAPTERS     " + count(Route.MAIN), MINT));
        Route.CHAPTERS.forEach((section, tasks) -> {
            boolean selected = section == view.selected.group.chapter() && !view.selected.group.optional;
            JButton entry = button(section.chapterTitle() + "   " + count(tasks), selected, () -> {
                Step next = tasks.stream().filter(s -> !view.done.contains(s.id)).findFirst().orElse(tasks.get(0));
                change(j -> j.select(next));
                switchTab(0);
            });
            entry.setHorizontalAlignment(SwingConstants.LEFT);
            entry.setToolTipText(section.anchor.replace('_', ' '));
            add(entry);
        });
        add(button("Back to current step", false, () -> switchTab(0)));
    }

    private void change(Consumer<Journey> action) {
        if (displayedProfile != null) edit.accept(displayedProfile, action);
    }

    private void context(Step step) {
        if ("kit".equals(step.id) && show.contains(Display.SUPPLIES)) {
            add(caption("EQUIPPED  /  CARRIED", MINT));
            view.facts.kit.forEach((label, present) ->
                add(caption((present ? "✓   " : "–   ") + label, present ? MINT : SOFT)));
        }
        if ("laps".equals(step.id)) {
            if (show.contains(Display.TRIP)) {
                add(caption("TRIP TARGET     " + view.target + " LAPS", MINT));
                JPanel targets = row();
                for (int n : new int[]{50, 100, 150}) {
                    targets.add(button(String.valueOf(n), n == view.target, () -> change(j -> j.setTarget(n))));
                }
                add(targets);
                JPanel adjust = row();
                adjust.add(button("−1 lap", false, () -> change(j -> j.adjust(-1))));
                adjust.add(button("+1 lap", false, () -> change(j -> j.adjust(1))));
                adjust.add(button("Custom", false, this::customTarget));
                add(adjust);
            }
            add(button("Leave the course now", false, () -> change(j -> j.select(Route.lookup("return")))));
        }
        if ("store".equals(step.id) || "goal".equals(step.id)) {
            if (show.contains(Display.GP)) {
                add(caption("GP TARGET    /    10M MINIMUM", GOLD));
                JPanel goals = row();
                for (int n : new int[]{10, 15, 20})
                    goals.add(button(n + "m", n == view.goldMillions, () -> change(j -> j.setGoldMillions(n))));
                add(goals);
            }
            add(button("Start another trip", false, () -> change(j -> j.repeat(false))));
        }
        if (step.group == Section.WILD || "watch".equals(step.id))
            add(button("Died? Rebuild supplies", false, () -> change(j -> j.repeat(true))));
        if (show.contains(Display.LINKS)) {
            if ("endPvm".equals(step.id)) link("Open the PvM route", Route.PVM);
            if ("watch".equals(step.id) || "kit".equals(step.id) || "pyramid".equals(step.id)) {
                JPanel links = row();
                links.add(button("Tanking  ↗", false, () -> LinkBrowser.browse(Route.TANK)));
                links.add(button("Regear  ↗", false, () -> LinkBrowser.browse(Route.REGEAR)));
                add(links);
            }
            if ("alternative".equals(step.id) || "plan".equals(step.id)) link("UIM money making", Route.MONEY);
        }
    }

    private void customTarget() {
        // A modal dialog still processes incoming profile changes on the Swing event thread.
        String profile = displayedProfile;
        if (profile == null) return;
        JSpinner n = new JSpinner(new SpinnerNumberModel(view.target, 1, 9999, 1));
        if (JOptionPane.showConfirmDialog(this, n, "Trip target in laps", JOptionPane.OK_CANCEL_OPTION)
            == JOptionPane.OK_OPTION && profile.equals(displayedProfile)) {
            try {
                n.commitEdit();
                int target = (int) n.getValue();
                change(j -> j.setTarget(target));
            } catch (java.text.ParseException ignored) { Toolkit.getDefaultToolkit().beep(); }
        }
    }

    private void checklist(List<Step> list) {
        Section prior = null;
        for (Step s : list) {
            boolean completed = view.done.contains(s.id);
            if (completed && !show.contains(Display.CHECKED) && s != view.selected) continue;
            if (s.group != prior) {
                long count = list.stream().filter(a -> a.group == s.group && view.done.contains(a.id)).count();
                long total = list.stream().filter(a -> a.group == s.group).count();
                add(caption(s.group.title.toUpperCase(java.util.Locale.ROOT) + "    " + count + " / " + total, SOFT));
                prior = s.group;
            }
            JPanel item = new JPanel(new BorderLayout());
            boolean selected = view.selected == s;
            item.setBackground(selected ? new Color(0x214641) : PANEL);
            JCheckBox box = new JCheckBox();
            box.setActionCommand(s.id);
            box.setIcon(EMPTY);
            box.setSelectedIcon(FINISHED);
            box.setSelected(completed);
            box.setOpaque(false);
            box.setBorder(null);
            box.setHorizontalAlignment(SwingConstants.CENTER);
            box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            box.setPreferredSize(new Dimension(26, 26));
            box.getAccessibleContext().setAccessibleName(s.title);
            box.setToolTipText((completed ? "Mark unfinished — " : "Mark finished — ") + s.title);
            box.addActionListener(e -> {
                boolean finished = box.isSelected();
                change(j -> j.setFinished(s, finished));
            });
            item.add(box, BorderLayout.WEST);
            JButton title = button(s.title, false, () -> change(j -> j.select(s)));
            title.setBackground(item.getBackground());
            title.setForeground(selected ? MINT : completed ? SOFT : TEXT);
            title.setHorizontalAlignment(SwingConstants.LEFT);
            title.setToolTipText(s.title);
            title.setFont(BODY.deriveFont(12f));
            item.add(title);
            add(item);
        }
    }

    private static Icon checkboxIcon(boolean finished) {
        return new Icon() {
            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
            @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
                Graphics2D g = (Graphics2D) graphics.create();
                prepare(g);
                g.translate(x, y);
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(finished || ((JCheckBox) c).getModel().isRollover() ? MINT : SOFT);
                if (finished) {
                    g.fillRoundRect(0, 0, 16, 16, 5, 5);
                    g.setColor(INK);
                    g.drawPolyline(new int[]{4, 7, 12}, new int[]{8, 11, 5}, 3);
                } else g.drawRoundRect(1, 1, 13, 13, 5, 5);
                g.dispose();
            }
        };
    }

    private void settings() {
        for (Display d : Display.values()) {
            if (d == Display.HUD) add(caption("ON SCREEN", MINT));
            if (d == Display.BEARING) add(caption("NAVIGATION", MINT));
            if (d == Display.CHECKED) add(caption("CHECKLIST", MINT));
            JButton setting = button("", false, () -> {
                if (!show.remove(d)) show.add(d);
                visibility.accept(Set.copyOf(show));
                rebuild();
            });
            setting.setText((show.contains(d) ? "  ✓    " : "  □    ") + d.label);
            setting.setHorizontalAlignment(SwingConstants.LEFT);
            setting.setForeground(show.contains(d) ? MINT : SOFT);
            setting.setFont(BODY);
            setting.setPreferredSize(new Dimension(WIDTH, 28));
            add(setting);
        }
        add(button("Restore all visuals", false, () -> {
            show.addAll(EnumSet.allOf(Display.class));
            visibility.accept(Set.copyOf(show));
            rebuild();
        }));
    }

    private void link(String text, String url) {
        add(button(text + "  ↗", false, () -> LinkBrowser.browse(url)));
    }

    private static JPanel row() {
        JPanel p = new JPanel(new GridLayout(1, 0, 3, 0));
        p.setOpaque(false);
        return p;
    }

    private static JLabel caption(String text, Color color) {
        JLabel l = new JLabel("  " + text);
        l.setFont(SMALL);
        l.setForeground(color);
        l.setPreferredSize(new Dimension(WIDTH, 22));
        return l;
    }

    private static JButton button(String label, boolean accent, Runnable action) {
        JButton b = new JButton(label) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                prepare(g);
                boolean hover = isEnabled() && getModel().isRollover();
                g.setColor(hover ? getBackground().brighter() : getBackground());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g.setColor(isEnabled() ? getForeground() : SOFT.darker());
                g.setFont(getFont());
                FontMetrics fm = g.getFontMetrics();
                int x = getHorizontalAlignment() == LEFT ? 3 : (getWidth() - fm.stringWidth(getText())) / 2;
                g.drawString(getText(), x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                if (hasFocus()) g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 5, 5);
                g.dispose();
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

    private static final class Header extends JComponent {
        private final String chapter;
        Header(String chapter) { this.chapter = chapter; }
        @Override public Dimension getPreferredSize() { return new Dimension(WIDTH, 54); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            prepare(g);
            g.setColor(EDGE);
            g.fillPolygon(new int[]{126, 168, 186, 200, 221, 221, 126}, new int[]{51, 12, 32, 20, 41, 51, 51}, 7);
            g.setColor(new Color(0x28564F));
            g.fillPolygon(new int[]{135, 178, 200, 215, 215}, new int[]{51, 26, 44, 32, 51}, 5);
            g.setColor(GOLD);
            g.fillOval(186, 7, 9, 9);
            g.setFont(SMALL);
            g.drawString("PRIF GUIDE", 6, 17);
            g.setFont(TITLE);
            g.setColor(TEXT);
            g.drawString(chapter, 6, 39);
            g.dispose();
        }
    }
}
