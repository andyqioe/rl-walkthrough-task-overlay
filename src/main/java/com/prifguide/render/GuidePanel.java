package com.prifguide.render;

import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.route.Journey;
import com.prifguide.route.Route;
import com.prifguide.route.Section;
import com.prifguide.route.Step;
import java.awt.*;
import java.util.Locale;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.*;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.LinkBrowser;
import static com.prifguide.render.ui.Controls.*;
import static com.prifguide.render.ui.Theme.*;

public final class GuidePanel extends PluginPanel {
    private static final int WIDTH = GuideCard.SIDEBAR_WIDTH;
    private static final String[] TABS = {"Route", "Extras", "Display"};
    private final BiConsumer<String, Consumer<Journey>> edit;
    private final Consumer<DisplaySettings> saveDisplay;
    private DisplaySettings display;
    private final JLabel card = new JLabel(), purse = new JLabel();
    private final GuideCard renderer = GuideCard.sidebar();
    private int tab;
    private boolean active, chaptersOpen;
    private String displayedProfile;
    private ImageIcon icon;
    private View view;
    private int stored = -1, coins = -1;

    public GuidePanel(DisplaySettings initial, BiConsumer<String, Consumer<Journey>> edit, Consumer<DisplaySettings> saveDisplay) {
        this.edit = edit;
        this.saveDisplay = saveDisplay;
        display = initial;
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

    public void setDisplay(DisplaySettings settings) {
        display = settings;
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
        add(new Art.Header(chaptersOpen || view == null ? "UIM Walkthrough" : view.selected.group.chapterTitle()));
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
            add(caption(WIDTH, "Log in to load your checklist", SOFT));
            if (display.visible.contains(Display.LINKS)) add(link("Walkthrough on OSRS Wiki", Route.GUIDE));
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
            if (display.visible.contains(Display.GP) && (!view.selected.group.optional || view.selected.id.equals("alternative")))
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
            if (display.visible.contains(Display.LINKS)) add(link("Open the wiki chapter", Route.guideFor(selected)));
        }
        revalidate();
        repaint();
    }

    private String count(List<Step> steps) {
        return count(steps, null);
    }

    private String count(List<Step> steps, Section group) {
        int finished = 0, total = 0;
        for (Step step : steps) {
            if (group != null && step.group != group) continue;
            total++;
            if (view.done.contains(step.id)) finished++;
        }
        return finished + " / " + total;
    }

    private void chapterPicker() {
        add(caption(WIDTH, "CHAPTERS     " + count(Route.MAIN), MINT));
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
        if ("kit".equals(step.id) && display.visible.contains(Display.SUPPLIES)) {
            add(caption(WIDTH, "EQUIPPED  /  CARRIED", MINT));
            view.facts.kit.forEach((label, present) ->
                add(caption(WIDTH, (present ? "✓   " : "–   ") + label, present ? MINT : SOFT)));
        }
        if ("laps".equals(step.id)) {
            if (display.visible.contains(Display.TRIP)) {
                add(caption(WIDTH, "TRIP TARGET     " + view.target + " LAPS", MINT));
                add(choices(view.target, "", n -> change(j -> j.setTarget(n)), 50, 100, 150));
                add(row(button("−1 lap", false, () -> change(j -> j.adjust(-1))),
                    button("+1 lap", false, () -> change(j -> j.adjust(1))),
                    button("Custom", false, this::customTarget)));
            }
            add(button("Leave the course now", false, () -> change(j -> j.select(Route.lookup("return")))));
        }
        if ("store".equals(step.id) || "goal".equals(step.id)) {
            if (display.visible.contains(Display.GP)) {
                add(caption(WIDTH, "GP TARGET    /    10M MINIMUM", GOLD));
                add(choices(view.goldMillions, "m", n -> change(j -> j.setGoldMillions(n)), 10, 15, 20));
            }
            add(button("Start another trip", false, () -> change(j -> j.repeat(false))));
        }
        if (step.group == Section.WILD || "watch".equals(step.id))
            add(button("Died? Rebuild supplies", false, () -> change(j -> j.repeat(true))));
        if (display.visible.contains(Display.LINKS)) {
            if ("endPvm".equals(step.id)) add(link("Open the PvM route", Route.PVM));
            if ("watch".equals(step.id) || "kit".equals(step.id) || "pyramid".equals(step.id)) {
                add(row(link("Tanking", Route.TANK), link("Regear", Route.REGEAR)));
            }
            if ("alternative".equals(step.id) || "plan".equals(step.id)) add(link("UIM money making", Route.MONEY));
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
            if (completed && !display.visible.contains(Display.CHECKED) && s != view.selected) continue;
            if (s.group != prior) {
                add(caption(WIDTH, s.group.title.toUpperCase(Locale.ROOT) + "    " + count(list, s.group), SOFT));
                prior = s.group;
            }
            add(checkItem(s.id, s.title, completed, view.selected == s,
                finished -> change(j -> j.setFinished(s, finished)), () -> change(j -> j.select(s))));
        }
    }

    private void changeDisplay(DisplaySettings next) {
        setDisplay(next);
        saveDisplay.accept(next);
    }

    private void settings() {
        for (Display d : Display.values()) {
            if (d == Display.HUD) add(caption(WIDTH, "ON SCREEN", MINT));
            if (d == Display.BEARING) add(caption(WIDTH, "NAVIGATION", MINT));
            if (d == Display.CHECKED) add(caption(WIDTH, "CHECKLIST", MINT));
            add(toggle(WIDTH, d.label, display.visible.contains(d), () -> changeDisplay(display.toggle(d))));
            if (d == Display.HUD) {
                OverlayStyle style = display.style;
                JButton plain = toggle(WIDTH, "Text only", style.textOnly, () ->
                    changeDisplay(new DisplaySettings(display.visible,
                        new OverlayStyle(!display.style.textOnly, display.style.fontSize))));
                plain.setToolTipText("Hide the overlay and label backgrounds. Show progress as numbers without bars.");
                add(plain);
                add(slider(WIDTH, "Font size", OverlayStyle.MIN_SIZE, OverlayStyle.MAX_SIZE, style.fontSize, " px", size -> {
                    if (size == display.style.fontSize) return;
                    // Keep the slider mounted so arrow keys continue to work.
                    display = new DisplaySettings(display.visible, new OverlayStyle(display.style.textOnly, size));
                    saveDisplay.accept(display);
                }));
            }
        }
        add(button("Restore all visuals", false, () -> changeDisplay(DisplaySettings.DEFAULT)));
    }

    private static JButton link(String text, String url) {
        return button(text + "  ↗", false, () -> LinkBrowser.browse(url));
    }
}
