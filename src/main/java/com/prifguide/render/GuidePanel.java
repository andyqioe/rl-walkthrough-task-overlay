package com.prifguide.render;

import com.prifguide.render.ui.Controls;
import com.prifguide.render.ui.GlassTheme;
import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.route.Journey;
import com.prifguide.route.Route;
import com.prifguide.route.Section;
import com.prifguide.route.Step;
import java.awt.*;
import java.util.Locale;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.LinkBrowser;
import static com.prifguide.render.ui.Controls.caption;
import static com.prifguide.render.ui.Controls.row;
import static com.prifguide.render.ui.Theme.SMALL;

public final class GuidePanel extends PluginPanel {
    @FunctionalInterface
    public interface Editor {
        void apply(String profile, Consumer<Journey> action, boolean selecting);
    }

    @FunctionalInterface
    public interface HelperControl {
        void toggle(String profile, Step selected, String activeQuest);
    }

    private static final int WIDTH = GuideCard.SIDEBAR_WIDTH;
    private static final String[] TABS = {"Route", "Extras", "Display"};
    private final Editor edit;
    private final Consumer<DisplaySettings> saveDisplay;
    private final HelperControl helper;
    private DisplaySettings display;
    private Controls widgets;
    private GlassTheme theme;
    private volatile boolean instructionVisible;
    private final JLabel card = new JLabel(), purse = new JLabel();
    private final GuideCard renderer = GuideCard.sidebar();
    private int tab;
    private boolean active, chaptersOpen, detailsOpen;
    private String displayedProfile;
    private ImageIcon icon;
    private View view;
    private int stored = -1, coins = -1;

    GuidePanel(DisplaySettings initial, Editor edit, Consumer<DisplaySettings> saveDisplay) {
        this(initial, edit, saveDisplay, (key, step, name) -> {});
    }

    public GuidePanel(DisplaySettings initial, Editor edit, Consumer<DisplaySettings> saveDisplay,
                      HelperControl helper) {
        this.edit = edit;
        this.saveDisplay = saveDisplay;
        this.helper = helper;
        display = initial;
        setBorder(BorderFactory.createEmptyBorder(4, 6, 8, 6));
        applyTheme(initial.style.theme);
        getScrollPane().getVerticalScrollBar().setUnitIncrement(20);
        getScrollPane().getViewport().addChangeListener(e -> updateInstructionVisibility());
        getScrollPane().setBorder(null);
        purse.setToolTipText("Last Man Standing coffer and coins carried in your inventory");
        purse.setFont(SMALL);
        purse.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private void applyTheme(GlassTheme next) {
        if (theme == next) return;
        theme = next;
        widgets = new Controls(theme);
        setBackground(theme.base);
        getScrollPane().getViewport().setBackground(theme.base);
        getScrollPane().getViewport().getView().setBackground(theme.base);
        purse.setForeground(theme.gold);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        theme.paint((Graphics2D) graphics, 0, 0, getWidth(), getHeight(), 18);
    }

    /** Publish only the visibility flag to the client thread. Swing bounds stay on the EDT. */
    public boolean showsInstruction() {
        return instructionVisible;
    }

    private void updateInstructionVisibility() {
        Rectangle viewport = getScrollPane().getViewport().getViewRect();
        instructionVisible = active && card.getParent() == this && (viewport.height == 0
            || viewport.y <= card.getY() && viewport.getMaxY() >= card.getY() + card.getHeight());
    }

    @Override public void onActivate() {
        active = true;
        rebuild();
    }

    @Override public void onDeactivate() {
        active = false;
        instructionVisible = false;
    }

    public void setDisplay(DisplaySettings settings) {
        display = settings;
        applyTheme(settings.style.theme);
        rebuild();
    }

    public void showView(String profileKey, View next) {
        displayedProfile = profileKey;
        View previous = view;
        view = next;
        if (!active || tab == 2 || previous == next) return;
        boolean changedStep = previous != null && next != null
            && (next.selected != previous.selected || next.followingQuest != previous.followingQuest
                || next.followingQuest && !next.title.equals(previous.title));
        if (previous == null || next == null || changedStep || next.helperStatus != previous.helperStatus
            || next.manual != previous.manual
            || !next.done.equals(previous.done) || next.target != previous.target
            || next.goldMillions != previous.goldMillions || next.later != previous.later
            || "kit".equals(next.selected.id) && !next.facts.kit.equals(previous.facts.kit)) {
            rebuild();
            if (changedStep) top();
        } else {
            updateCard();
        }
    }

    private void updateCard() {
        Image image = renderer.render(needsCard() ? view : null, theme);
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

    private boolean collapsible() {
        // Show details keeps the full instruction and all readings accessible from the checklist.
        return tab == 0 && !view.followingQuest && theme == GlassTheme.TIDE && display.visible.contains(Display.HUD)
            && display.visible.contains(Display.INSTRUCTION) && !display.style.textOnly;
    }

    private boolean needsCard() { return view != null && (detailsOpen || !collapsible()); }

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
        if (view != null && !view.followingQuest && tab != 2 && !chaptersOpen) {
            Section group = view.selected.group;
            List<Step> steps = group.optional ? Route.EXTRAS : Route.CHAPTERS.get(group.chapter());
            add(new Art.Header(theme, group.optional ? "Extras" : group.chapterTitle(), finished(steps), steps.size()));
        } else {
            add(new Art.Header(theme, chaptersOpen ? "Chapters" : TABS[tab], 0, 0));
        }
        JPanel tabs = row();
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            tabs.add(widgets.button(TABS[i], i == tab, () -> switchTab(index)));
        }
        add(tabs);
        if (tab == 2) {
            settings();
        } else if (view == null) {
            updateCard();
            add(caption(WIDTH, "Log in to load your checklist", theme.muted));
            if (display.visible.contains(Display.LINKS)) add(link("Walkthrough on OSRS Wiki", Route.GUIDE));
        } else if (chaptersOpen) {
            chapterPicker();
        } else {
            Step selected = view.selected;
            updateCard();
            if (view.followingQuest || selected.quest != null && view.helperStatus != View.HelperStatus.FINISHED)
                add(questToggle(selected));
            if (view.followingQuest) add(card);
            if (tab == 0) {
                String chapter = view.followingQuest ? selected.group.chapterTitle() : "Chapters";
                JButton chapters = widgets.button(chapter + "    ▾", false, () -> {
                    chaptersOpen = true;
                    rebuild();
                    top();
                });
                if (collapsible()) {
                    add(row(chapters, widgets.button(detailsOpen ? "Hide details" : "Show details", detailsOpen, () -> {
                        detailsOpen = !detailsOpen;
                        rebuild();
                    })));
                } else add(chapters);
            }
            if (!view.followingQuest) {
                if (needsCard()) add(card);
                walkthroughControls(selected);
            }
            if (view.manual) add(widgets.button("Resume automatic checks", false,
                () -> change(j -> j.resumeTracking(selected))));
            checklist(tab == 0 ? Route.CHAPTERS.get(selected.group.chapter()) : Route.EXTRAS);
            if (display.visible.contains(Display.LINKS)) add(link("Open the wiki chapter", Route.guideFor(selected)));
        }
        updateInstructionVisibility();
        revalidate();
        repaint();
    }

    private JButton questToggle(Step selected) {
        boolean running = view.followingQuest;
        String activeQuest = running ? view.title : null;
        JButton toggle = widgets.toggle(WIDTH, running ? "Stop Quest Helper" : "Start Quest Helper", running,
            () -> helper.toggle(displayedProfile, selected, activeQuest));
        toggle.setEnabled(view.helperStatus != View.HelperStatus.UNAVAILABLE);
        toggle.setToolTipText(!toggle.isEnabled() ? "Enable Quest Helper in RuneLite's Plugin Hub"
            : running ? "Stop " + activeQuest + " and return to the walkthrough"
            : "Start guidance for " + selected.quest.getName());
        return toggle;
    }

    private void walkthroughControls(Step selected) {
        if (display.visible.contains(Display.GP) && (!selected.group.optional || selected.id.equals("alternative")))
            add(purse);
        List<Step> activeList = Route.stepsFor(selected);
        boolean last = activeList.indexOf(selected) == activeList.size() - 1;
        JPanel controls = new JPanel(new BorderLayout(3, 0));
        controls.setOpaque(false);
        JButton back = widgets.button("‹", false, () -> change(j -> j.move(-1)));
        back.setEnabled(selected != activeList.get(0));
        back.setToolTipText("Previous step");
        JButton next = widgets.button("›", false, () -> change(j -> j.move(1)));
        next.setEnabled(!last);
        next.setToolTipText("Next step without checking");
        controls.add(back, BorderLayout.WEST);
        controls.add(next, BorderLayout.EAST);
        boolean done = view.done.contains(selected.id);
        JButton action = widgets.button(done ? "Mark unfinished" : last ? "Mark finished" : "Check and continue",
            true, () -> change(j -> {
                if (done) j.setFinished(selected, false);
                else j.checkAndAdvance(selected);
            }));
        controls.add(action, BorderLayout.CENTER);
        add(controls);
        context(selected);
    }

    private int finished(List<Step> steps) {
        int total = 0;
        for (Step step : steps) if (view.done.contains(step.id)) total++;
        return total;
    }

    private String count(List<Step> steps) {
        return finished(steps) + " / " + steps.size();
    }

    private void chapterPicker() {
        add(caption(WIDTH, "CHAPTERS     " + count(Route.MAIN), theme.accent));
        Route.CHAPTERS.forEach((section, tasks) -> {
            boolean selected = section == view.selected.group.chapter() && !view.selected.group.optional;
            JButton entry = widgets.button(section.chapterTitle() + "   " + count(tasks), selected, () -> {
                Step next = tasks.stream().filter(s -> !view.done.contains(s.id)).findFirst().orElse(tasks.get(0));
                select(next);
                switchTab(0);
            });
            entry.setHorizontalAlignment(SwingConstants.LEFT);
            entry.setToolTipText(section.anchor.replace('_', ' '));
            add(entry);
        });
        add(widgets.button("Back to current step", false, () -> switchTab(0)));
    }

    private void change(Consumer<Journey> action) {
        if (displayedProfile != null) edit.apply(displayedProfile, action, false);
    }

    private void select(Step step) {
        // Clicking the current title can restart a helper the player stopped.
        if (displayedProfile != null) edit.apply(displayedProfile, j -> j.select(step), true);
    }

    private void context(Step step) {
        if ("kit".equals(step.id) && display.visible.contains(Display.SUPPLIES)) {
            add(caption(WIDTH, "EQUIPPED  /  CARRIED", theme.accent));
            view.facts.kit.forEach((label, present) ->
                add(caption(WIDTH, (present ? "✓   " : "–   ") + label, present ? theme.accent : theme.muted)));
        }
        if ("laps".equals(step.id)) {
            if (display.visible.contains(Display.TRIP)) {
                add(caption(WIDTH, "TRIP TARGET     " + view.target + " LAPS", theme.accent));
                add(widgets.choices(view.target, "", n -> change(j -> j.setTarget(n)), 50, 100, 150));
                add(row(widgets.button("−1 lap", false, () -> change(j -> j.adjust(-1))),
                    widgets.button("+1 lap", false, () -> change(j -> j.adjust(1))),
                    widgets.button("Custom", false, this::customTarget)));
            }
            add(widgets.button("Leave the course now", false, () -> change(j -> j.select(Route.lookup("return")))));
        }
        if ("store".equals(step.id) || "goal".equals(step.id)) {
            if (display.visible.contains(Display.GP)) {
                add(caption(WIDTH, "GP TARGET    /    10M MINIMUM", theme.gold));
                add(widgets.choices(view.goldMillions, "m", n -> change(j -> j.setGoldMillions(n)), 10, 15, 20));
            }
            add(widgets.button("Start another trip", false, () -> change(j -> j.repeat(false))));
        }
        if (step.group == Section.WILD || "watch".equals(step.id))
            add(widgets.button("Died? Rebuild supplies", false, () -> change(j -> j.repeat(true))));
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
        int start = 0;
        while (start < list.size()) {
            Section group = list.get(start).group;
            int end = start + 1;
            while (end < list.size() && list.get(end).group == group) end++;
            boolean heading = true;
            for (int index = start; index < end; index++) {
                Step step = list.get(index);
                boolean completed = view.done.contains(step.id);
                if (completed && !display.visible.contains(Display.CHECKED) && step != view.selected) continue;
                if (heading) {
                    String label = start == 0 && end == list.size() && group == view.selected.group
                        ? "CHECKLIST      Step " + (list.indexOf(view.selected) + 1) + " of " + list.size()
                        : group.title.toUpperCase(Locale.ROOT) + "    " + count(list.subList(start, end));
                    add(caption(WIDTH, label, theme.muted));
                    heading = false;
                }
                add(widgets.checkItem(step.id, step.title, taskHint(step), completed, view.selected == step ? index + 1 : 0,
                    finished -> change(j -> j.setFinished(step, finished)), () -> select(step)));
            }
            start = end;
        }
    }

    private String taskHint(Step step) {
        if (step.quest == null) return step.title;
        boolean available = view.helperStatus != View.HelperStatus.UNAVAILABLE
            && (step.quest != view.selected.quest || view.helperStatus != View.HelperStatus.FINISHED);
        return (available ? "Start Quest Helper" : "Quest") + " — " + step.quest.getName()
            + (step.checkOnQuestFinish ? "  ·  Supports automatic checks" : "  ·  Check manually");
    }

    private void changeDisplay(DisplaySettings next) {
        setDisplay(next);
        saveDisplay.accept(next);
    }

    private void settings() {
        add(caption(WIDTH, "GLASS THEME", theme.accent));
        add(widgets.themes(choice -> {
            if (choice != theme)
                changeDisplay(new DisplaySettings(display.visible, display.style.withTheme(choice)));
        }));
        for (Display d : Display.values()) {
            if (d == Display.HUD) add(caption(WIDTH, "ON SCREEN", theme.accent));
            if (d == Display.BEARING) add(caption(WIDTH, "NAVIGATION", theme.accent));
            if (d == Display.CHECKED) add(caption(WIDTH, "CHECKLIST", theme.accent));
            JButton toggle = widgets.toggle(WIDTH, d.label, display.visible.contains(d), () -> changeDisplay(display.toggle(d)));
            if (d == Display.LEDGER)
                toggle.setToolTipText("Use a compact HUD with RuneScape headings and item icons. Turn off for the glass HUD.");
            if (d == Display.QUEST_WIDE)
                toggle.setToolTipText("Include supplies for the whole quest below the current step. The sidebar always lists both.");
            add(toggle);
            if (d == Display.HUD) {
                OverlayStyle style = display.style;
                JButton plain = widgets.toggle(WIDTH, "Text only", style.textOnly, () ->
                    changeDisplay(new DisplaySettings(display.visible,
                        display.style.withTextOnly(!display.style.textOnly))));
                plain.setToolTipText("Hide the overlay and label backgrounds. Show progress as numbers without bars.");
                add(plain);
                add(widgets.slider(WIDTH, "Font size", OverlayStyle.MIN_SIZE, OverlayStyle.MAX_SIZE, style.fontSize, " px", size -> {
                    if (size == display.style.fontSize) return;
                    // Keep the slider mounted so arrow keys continue to work.
                    display = new DisplaySettings(display.visible, display.style.withFontSize(size));
                    saveDisplay.accept(display);
                }));
            }
        }
        add(widgets.button("Restore all visuals", false, () -> changeDisplay(DisplaySettings.DEFAULT)));
    }

    private JButton link(String text, String url) {
        return widgets.button(text + "  ↗", false, () -> LinkBrowser.browse(url));
    }
}
