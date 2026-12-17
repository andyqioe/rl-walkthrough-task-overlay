package com.prifguide.render;

import com.prifguide.quest.QuestGuidance;
import com.prifguide.render.ui.CardRenderer;
import com.prifguide.render.ui.GlassTheme;
import com.prifguide.render.ui.OverlayStyle;
import com.prifguide.render.ui.Theme;
import com.prifguide.route.Counter;
import com.prifguide.route.Facts;
import com.prifguide.route.Journey;
import com.prifguide.route.TestPlayer;
import com.prifguide.route.Route;
import com.prifguide.route.Step;
import com.prifguide.route.Section;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import net.runelite.api.Skill;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuidePanelTest {
    @Test void titleClicksSelectQuestsAndCheckboxClicksOnlyEditProgress() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            j.select(Route.lookup("mtaFight"));
            j.observe(TestPlayer.facts(3201, 3212));
            Step task = j.selected();
            AtomicReference<Boolean> selection = new AtomicReference<>();
            GuidePanel panel = new GuidePanel(DisplaySettings.DEFAULT, (key, action, selecting) -> {
                assertEquals("player", key);
                selection.set(selecting);
                action.accept(j);
            }, ignored -> {});
            panel.onActivate();
            panel.showView("player", new View(j, DisplaySettings.DEFAULT));
            assertNull(selection.get());
            assertTrue(find(panel, task.title).getToolTipText().contains("Start Quest Helper"));
            assertTrue(find(panel, "Protect from Melee").getToolTipText().contains("Check manually"));
            click(panel, task.title);
            assertTrue(selection.get());
            assertFalse(j.done().contains(task.id));
            checkbox(panel, task).doClick(0);
            assertFalse(selection.get());
            assertTrue(j.done().contains(task.id));
            click(panel, "Tree Gnome Village");
            assertTrue(selection.get());
            assertSame(Route.lookup("mtaVillage"), j.selected());
            panel.onDeactivate();
        });
    }

    @Test void helperToggleTracksTheManagerWithoutChangingProgressOrPreferences() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = TestPlayer.arenaJourney();
            Step task = Route.lookup("mtaMerlin");
            j.select(task);
            String before = j.encode();
            DisplaySettings settings = DisplaySettings.read("QUEST_HELPER", null, null);
            AtomicReference<Step> start = new AtomicReference<>();
            AtomicReference<String> stop = new AtomicReference<>();
            GuidePanel panel = new GuidePanel(settings, (key, action, selecting) -> fail("Unexpected checklist edit"),
                ignored -> fail("Unexpected preference change"), (key, selected, name) -> {
                assertEquals("player", key);
                if (name == null) start.set(selected);
                else stop.set(name);
            });
            panel.onActivate();
            panel.showView("player", new View(j, settings, null, null, View.HelperStatus.UNAVAILABLE));
            assertFalse(find(panel, "Start Quest Helper").isEnabled());
            click(panel, "Start Quest Helper");
            assertNull(start.get());

            panel.showView("player", new View(j, settings));
            assertNotNull(find(panel, "Check and continue"));
            assertFalse(find(panel, "Start Quest Helper").isSelected());
            click(panel, "Start Quest Helper");
            assertSame(task, start.get());
            assertNull(find(panel, "Stop Quest Helper"), "Wait for the actual helper to start");

            QuestGuidance quest = new QuestGuidance("Merlin's Crystal", "Talk to King Arthur.", null);
            panel.showView("player", new View(j, settings, quest, null));
            assertTrue(panel.showsInstruction());
            assertNull(find(panel, "Check and continue"));
            assertNull(find(panel, "Show details"));
            assertNull(find(panel, "Use walkthrough"));
            assertNull(find(panel, "Resume Quest Helper"));
            assertNull(find(panel, "Start Quest Helper"));
            assertTrue(find(panel, "Stop Quest Helper").isSelected());

            QuestGuidance external = new QuestGuidance("Cook's Assistant", "Talk to the Cook.", null);
            panel.showView("player", new View(j, settings, external, null));
            click(panel, "Stop Quest Helper");
            assertEquals(external.name, stop.get());
            assertNotNull(find(panel, "Stop Quest Helper"), "Wait for the actual helper to stop");
            panel.showView("player", new View(j, settings));
            assertNull(find(panel, "Stop Quest Helper"));
            assertNotNull(find(panel, "Start Quest Helper"));
            assertNotNull(find(panel, "Check and continue"));
            assertEquals(before, j.encode());
            click(panel, "Display");
            assertNull(find(panel, "Follow Quest Helper"));
            panel.onDeactivate();
        });
    }

    @Test void completedAndUnlinkedStepsStillFollowAndStopAnExternalHelper() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = TestPlayer.arenaJourney();
            DisplaySettings settings = DisplaySettings.DEFAULT;
            QuestGuidance quest = new QuestGuidance("Cook's Assistant", "Talk to the Cook.", null);
            AtomicReference<String> stop = new AtomicReference<>();
            GuidePanel panel = new GuidePanel(settings, (key, action, selecting) -> fail(),
                ignored -> fail(), (key, selected, name) -> stop.set(name));
            panel.onActivate();
            Step merlin = Route.lookup("mtaMerlin");
            j.select(merlin);
            j.completeQuest(merlin.quest);
            for (Step task : List.of(merlin, Route.lookup("laps"))) {
                j.select(task);
                panel.showView("player", new View(j, settings, quest, null));
                click(panel, "Stop Quest Helper");
                assertEquals(quest.name, stop.getAndSet(null));
                View.HelperStatus status = task == merlin ? View.HelperStatus.FINISHED : View.HelperStatus.READY;
                panel.showView("player", new View(j, settings, null, null, status));
                assertNull(find(panel, "Stop Quest Helper"));
                assertNull(find(panel, "Start Quest Helper"));
                assertTrue(j.done().contains(merlin.id));
                assertSame(task, j.selected());
            }
            panel.onDeactivate();
        });
    }

    @Test void questToggleUsesTheJournalIndependentlyOfManualCheckmarks() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = TestPlayer.arenaJourney();
            DisplaySettings settings = DisplaySettings.DEFAULT;
            GuidePanel panel = new GuidePanel(settings, (key, action, selecting) -> fail(), ignored -> fail());
            panel.onActivate();
            for (Step task : List.of(Route.lookup("mtaMerlin"), Route.lookup("mtaPrayer"))) {
                j.select(task);
                j.setFinished(task, true);
                panel.showView("player", new View(j, settings, null, null, View.HelperStatus.READY));
                assertTrue(find(panel, "Start Quest Helper").isEnabled());
                assertTrue(checkbox(panel, task).isSelected());
                j.setFinished(task, false);
                panel.showView("player", new View(j, settings, null, null, View.HelperStatus.FINISHED));
                assertNull(find(panel, "Start Quest Helper"));
                assertFalse(checkbox(panel, task).isSelected());
            }
            panel.onDeactivate();
        });
    }

    @Test void visibilityAndGoalMetersAreIndependent() {
        Journey j = new Journey();
        j.select(Route.lookup("laps"));
        Facts f = TestPlayer.facts(3004, 3937);
        f.wild = f.paid = f.open = true;
        Set<Display> show = EnumSet.allOf(Display.class);
        View v = snapshot(j, f, show);
        assertEquals(3, v.meters.size());
        assertEquals("613,967 XP left", v.meters.get(0).value);
        assertNotNull(v.tripInfo);
        for (Display d : Display.values()) {
            show.remove(d);
            assertEquals(show, Display.read(Display.hidden(show)));
        }
        v = snapshot(j, f, show);
        assertTrue(v.meters.isEmpty());
        assertNull(v.bearing);
        assertNull(v.supplies);
        assertNull(v.tripInfo);
        assertNull(v.warning);
    }

    @Test void stretchGoalMeterUsesChosenAmount() {
        Journey j = new Journey();
        j.select(Route.lookup("goal"));
        j.setGoldMillions(20);
        Facts f = TestPlayer.facts(3139, 3634);
        f.stored = 10_000_000;
        f.coins = 0;
        f.xp.put(Skill.AGILITY, 737627);
        View v = snapshot(j, f, EnumSet.allOf(Display.class));
        assertEquals(0.5, v.meters.get(1).fraction);
    }

    @Test void inactivePanelDefersChangesAndEditsTheLatestCharacterOnActivation() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            Facts f = TestPlayer.facts(3090, 3475);
            Set<Display> show = EnumSet.allOf(Display.class);
            AtomicReference<String> edited = new AtomicReference<>();
            GuidePanel panel = new GuidePanel(DisplaySettings.DEFAULT, (key, action, selecting) -> edited.set(key), ignored -> {});
            panel.showView("first", snapshot(j, f, show));
            assertNull(find(panel, "Route"));
            panel.onActivate();
            JButton original = find(panel, "Route");
            assertNotNull(original);
            panel.onDeactivate();
            j.select(Route.lookup("laps"));
            panel.showView("second", snapshot(j, f, show));
            assertSame(original, find(panel, "Route"));
            assertNull(find(panel, "+1 lap"));
            panel.onActivate();
            click(panel, "+1 lap");
            assertEquals("second", edited.get());
            panel.onDeactivate();
            panel.showView(null, null);
            panel.onActivate();
            assertNull(find(panel, "+1 lap"));
        });
    }

    @Test void profileVisibilityReplacesSettingsWithoutWritingThemBack() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AtomicReference<Set<Display>> saved = new AtomicReference<>();
            GuidePanel panel = new GuidePanel(DisplaySettings.DEFAULT, (key, action, selecting) -> {}, settings -> saved.set(settings.visible));
            panel.onActivate();
            click(panel, "Display");
            panel.setDisplay(new DisplaySettings(Set.of(Display.HUD), OverlayStyle.DEFAULT));
            assertNull(saved.get());
            assertTrue(find(panel, Display.HUD.label).getText().contains("✓"));
            assertFalse(find(panel, Display.XP.label).getText().contains("✓"));
            click(panel, Display.XP.label);
            assertEquals(Set.of(Display.HUD, Display.XP), saved.get());
            panel.onDeactivate();
            panel.setDisplay(new DisplaySettings(Set.of(Display.MINIMAP), OverlayStyle.DEFAULT));
            panel.onActivate();
            click(panel, Display.GP.label);
            assertEquals(Set.of(Display.MINIMAP, Display.GP), saved.get());
        });
    }

    private static JSlider fontSlider(GuidePanel panel) {
        return Stream.of(panel.getComponents()).filter(Container.class::isInstance)
            .flatMap(c -> Stream.of(((Container) c).getComponents()))
            .filter(JSlider.class::isInstance).map(JSlider.class::cast)
            .filter(s -> "Font size".equals(s.getAccessibleContext().getAccessibleName()))
            .findFirst().orElseThrow();
    }

    @Test void overlayControlsFollowProfilesAndRestoreWithoutChangingOtherSettings() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AtomicReference<DisplaySettings> saved = new AtomicReference<>();
            GuidePanel panel = new GuidePanel(DisplaySettings.DEFAULT, (key, action, selecting) -> fail(), saved::set);
            panel.onActivate();
            click(panel, "Display");
            assertEquals(13, fontSlider(panel).getValue());
            click(panel, "Text only");
            assertEquals(new OverlayStyle(true, 13), saved.get().style);
            JSlider size = fontSlider(panel);
            size.setValueIsAdjusting(true);
            size.setValue(20);
            assertEquals(13, saved.get().style.fontSize);
            size.setValueIsAdjusting(false);
            assertSame(size, fontSlider(panel));
            assertEquals(new OverlayStyle(true, 20), saved.get().style);
            click(panel, Display.PATH.label);
            assertFalse(saved.get().visible.contains(Display.PATH));
            DisplaySettings profile = saved.getAndSet(null);
            panel.setDisplay(DisplaySettings.read("XP", "false", "11"));
            assertEquals(11, fontSlider(panel).getValue());
            assertFalse(find(panel, "Text only").getText().contains("✓"));
            panel.setDisplay(profile);
            assertNull(saved.get());
            assertTrue(find(panel, "Text only").getText().contains("✓"));
            assertEquals(20, fontSlider(panel).getValue());
            assertFalse(find(panel, Display.PATH.label).getText().contains("✓"));
            click(panel, "Restore all visuals");
            assertEquals(OverlayStyle.DEFAULT, saved.get().style);
            assertEquals(EnumSet.allOf(Display.class), saved.get().visible);
            assertEquals(13, fontSlider(panel).getValue());
        });
    }

    @Test void invalidAndLegacyOverlaySettingsKeepExistingVisibility() {
        for (String value : new String[] {null, "", "large", "10", "21", "999999999999"}) {
            DisplaySettings settings = DisplaySettings.read("GP,PATH", null, value);
            assertEquals(OverlayStyle.DEFAULT, settings.style);
            assertEquals(Display.read("GP,PATH"), settings.visible);
        }
        assertEquals(new OverlayStyle(true, 17), DisplaySettings.read(null, "true", "17").style);
    }

    @Test void themeSwitchesKeepOtherChoicesAndNeverEditTheJourney() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey journey = TestPlayer.arenaJourney();
            String before = journey.encode();
            AtomicReference<DisplaySettings> saved = new AtomicReference<>();
            DisplaySettings initial = DisplaySettings.read("PATH", "true", "17", "future-palette");
            assertEquals(GlassTheme.TIDE, initial.style.theme);
            GuidePanel panel = new GuidePanel(initial, (key, action, selecting) -> fail(), saved::set);
            panel.onActivate();
            click(panel, "Display");
            for (GlassTheme next : List.of(GlassTheme.PEARL, GlassTheme.PRISM, GlassTheme.TIDE)) {
                click(panel, next.label);
                DisplaySettings selection = saved.getAndSet(null);
                assertEquals(initial.style.withTheme(next), selection.style);
                assertEquals(initial.visible, selection.visible);
                for (GlassTheme option : GlassTheme.values())
                    assertEquals(option == next, find(panel, option.label).isSelected());
                panel.showView("profile", new View(journey, selection));
                click(panel, "Route");
                assertTrue(panel.showsInstruction());
                assertEquals(next.base, panel.getBackground());
                click(panel, "Display");
                assertFalse(panel.showsInstruction());
            }
            panel.setDisplay(DisplaySettings.read("GP", "false", "18", "PRISM"));
            assertNull(saved.get());
            assertTrue(find(panel, "Prism").isSelected());
            click(panel, "Text only");
            fontSlider(panel).setValue(12);
            click(panel, Display.GP.label);
            assertEquals(new OverlayStyle(true, 12).withTheme(GlassTheme.PRISM), saved.get().style);
            click(panel, "Restore all visuals");
            assertEquals(OverlayStyle.DEFAULT, saved.get().style);
            assertEquals(before, journey.encode());
            panel.onDeactivate();
        });
    }

    @Test void unchangedCardsSurviveIdleTicksButProgressUpdatesThem() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            j.select(Route.lookup("laps"));
            Facts f = TestPlayer.facts(3004, 3937);
            f.wild = f.paid = f.open = true;
            Set<Display> show = EnumSet.allOf(Display.class);
            GuidePanel panel = new GuidePanel(DisplaySettings.DEFAULT, (key, action, selecting) -> action.accept(j), ignored -> {});
            panel.onActivate();
            View first = snapshot(j, f, show);
            GuideCard hud = GuideCard.hud();
            GuideCard sidebar = GuideCard.sidebar();
            BufferedImage firstHud = hud.render(first);
            BufferedImage firstSidebar = sidebar.render(first);
            panel.showView("test", first);
            assertFalse(panel.showsInstruction());
            click(panel, "Show details");
            assertTrue(panel.showsInstruction());
            JLabel card = Stream.of(panel.getComponents()).filter(JLabel.class::isInstance)
                .map(JLabel.class::cast).filter(c -> c.getIcon() != null).findFirst().orElseThrow();
            var icon = card.getIcon();
            j.setFinished(Route.lookup("plan"), true);
            View idle = snapshot(j, f, show);
            panel.showView("test", idle);
            assertSame(icon, card.getIcon());
            assertSame(firstHud, hud.render(idle));
            show.remove(Display.INSTRUCTION);
            View withoutText = snapshot(j, f, show);
            BufferedImage hiddenTextHud = hud.render(withoutText);
            assertNotSame(firstHud, hiddenTextHud);
            assertTrue(hiddenTextHud.getHeight() < firstHud.getHeight());
            assertSame(firstSidebar, sidebar.render(withoutText));
            click(panel, "Display");
            JButton setting = find(panel, Display.XP.label);
            j.setTarget(150);
            j.adjust(1);
            View progressed = snapshot(j, f, show);
            panel.showView("test", progressed);
            assertSame(setting, find(panel, Display.XP.label));
            assertSame(icon, card.getIcon());
            assertNotSame(hiddenTextHud, hud.render(progressed));
            assertNotSame(firstSidebar, sidebar.render(progressed));
            click(panel, "Route");
            assertNotSame(icon, card.getIcon());
        });
    }

    @Test void switchChaptersResumeAndCrossABoundary() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            Facts f = TestPlayer.facts(3164, 3487);
            Set<Display> show = EnumSet.allOf(Display.class);
            GuidePanel panel = new GuidePanel(DisplaySettings.DEFAULT, (key, action, selecting) -> action.accept(j), ignored -> {});
            panel.onActivate();
            Step first = Route.CHAPTERS.get(Section.MTA).get(0);
            j.setFinished(first, true);
            panel.showView("test", snapshot(j, f, show));
            click(panel, "▾");
            int size = Route.CHAPTERS.get(Section.MTA).size();
            click(panel, Section.MTA.title + "   1 / " + size);
            assertEquals("mtaProtect", j.selected().id);
            panel.showView("test", snapshot(j, f, show));
            assertNotNull(checkbox(panel, first));
            assertNull(checkbox(panel, Route.lookup("goal")));
            click(panel, "‹");
            assertSame(first, j.selected());
            panel.showView("test", snapshot(j, f, show));
            click(panel, "‹");
            assertEquals("goal", j.selected().id);
            panel.showView("test", snapshot(j, f, show));
            click(panel, "Check and continue");
            assertSame(first, j.selected());
            assertSame(first, Journey.load(j.encode()).selected());
        });
    }

    @Test void exerciseRealSidebarControlsAndRender() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            Set<Display> show = EnumSet.allOf(Display.class);
            AtomicReference<Set<Display>> visible = new AtomicReference<>(show);
            GuidePanel panel = new GuidePanel(DisplaySettings.DEFAULT, (key, action, selecting) -> action.accept(j), settings -> visible.set(settings.visible));
            panel.onActivate();
            Facts f = TestPlayer.facts(3005, 3958);
            f.food = 17;
            f.paid = f.open = f.wild = true;
            f.stored = 3_605_000;
            f.coins = 1_240;
            f.restores = 4;
            f.tickets = f.streak = 31;
            f.xp.put(Skill.AGILITY, 320_000);
            j.select(Route.lookup("laps"));
            for (Step task : Route.MAIN.subList(0, 5)) j.setFinished(task, true);
            j.adjust(31);
            j.observe(f);
            View v = new View(j, show);
            panel.showView("test", v);
            BufferedImage route = paint(panel);
            click(panel, "150");
            assertEquals(150, j.target());
            click(panel, "+1 lap");
            assertEquals(32, j.laps());
            click(panel, "Leave the course now");
            assertEquals("return", j.selected().id);
            click(panel, "Extras");
            click(panel, "Fish to 53");
            assertEquals("grindFish", j.selected().id);
            click(panel, "Display");
            BufferedImage display = paint(panel);
            for (Display d : Display.values()) {
                click(panel, d.label);
                assertFalse(visible.get().contains(d));
            }
            click(panel, "Restore all visuals");
            assertEquals(show, visible.get());
            panel.showView(null, null);
            click(panel, "Route");
            paint(panel);
            if (Boolean.getBoolean("prif.preview")) wildernessPreview(route, display, v);
        });
    }

    @Test void everySidebarCheckboxCanFinishAndReopenItsOwnStep() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AtomicReference<Journey> current = new AtomicReference<>(new Journey());
            Set<Display> show = EnumSet.allOf(Display.class);
            GuidePanel panel = new GuidePanel(DisplaySettings.DEFAULT, (key, action, selecting) -> action.accept(current.get()), ignored -> {});
            panel.onActivate();
            Facts f = TestPlayer.facts(3090, 3475);
            f.coins = 0;
            for (boolean checked : new boolean[]{true, false}) {
                var lists = new java.util.ArrayList<>(Route.CHAPTERS.values());
                lists.add(Route.EXTRAS);
                for (var list : lists) {
                    current.get().select(list.get(0));
                    panel.showView("test", snapshot(current.get(), f, show));
                    click(panel, list == Route.EXTRAS ? "Extras" : "Route");
                    for (Step step : list) {
                        JCheckBox b = checkbox(panel, step);
                        assertNotNull(b, step.id);
                        assertTrue(b.isEnabled(), step.id);
                        assertNotEquals(checked, b.isSelected(), step.id);
                        b.doClick(0);
                        Journey restored = Journey.load(current.get().encode());
                        restored.observe(f);
                        current.set(restored);
                        assertEquals(checked, restored.done().contains(step.id), step.id);
                        panel.showView("test", new View(restored, show));
                        assertEquals(checked, checkbox(panel, step).isSelected(), step.id);
                    }
                }
            }
            assertTrue(current.get().done().isEmpty());
        });
    }

    @Test void epilogueLinksFollowTheSidebarVisibilitySetting() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            j.select(Route.lookup("endPvm"));
            Set<Display> show = EnumSet.allOf(Display.class);
            GuidePanel panel = new GuidePanel(DisplaySettings.DEFAULT, (key, action, selecting) -> action.accept(j), ignored -> {});
            panel.onActivate();
            panel.showView("test", snapshot(j, TestPlayer.facts(3090, 3475), show));
            assertTrue(Route.PVM.endsWith("/PvM_Route"));
            assertTrue(Route.guideFor(j.selected()).endsWith("#Epilogue_and_PvM_Guide"));
            assertNotNull(find(panel, "Open the PvM route  ↗"));
            assertNotNull(find(panel, "Open the wiki chapter  ↗"));
            show.remove(Display.LINKS);
            panel.setDisplay(new DisplaySettings(show, OverlayStyle.DEFAULT));
            assertNull(find(panel, "Open the PvM route  ↗"));
            assertNull(find(panel, "Open the wiki chapter  ↗"));
        });
    }

    @Test void activeStepCanBeReopenedWithFinishedTasksHidden() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            j.select(Route.lookup("goal"));
            Facts f = TestPlayer.facts(3090, 3475);
            Set<Display> show = EnumSet.allOf(Display.class);
            show.remove(Display.CHECKED);
            GuidePanel panel = new GuidePanel(new DisplaySettings(show, OverlayStyle.DEFAULT), (key, action, selecting) -> action.accept(j), ignored -> {});
            panel.onActivate();
            panel.showView("test", snapshot(j, f, show));
            checkbox(panel, j.selected()).doClick(0);
            panel.showView("test", snapshot(j, f, show));
            assertTrue(checkbox(panel, j.selected()).isSelected());
            click(panel, "Mark unfinished");
            f.xp.put(Skill.AGILITY, 737627);
            f.stored = 10_000_000;
            panel.showView("test", snapshot(j, f, show));
            assertFalse(checkbox(panel, j.selected()).isSelected());
            click(panel, "Resume automatic checks");
            j.observe(f);
            assertTrue(j.done().contains("goal"));
            j.select(Route.lookup("pyramid"));
            j.setFinished(j.selected(), false);
            panel.showView("test", snapshot(j, f, show));
            click(panel, "Check and continue");
            assertTrue(j.done().contains("pyramid"));
            assertEquals("watch", j.selected().id);
        });
    }

    private static View snapshot(Journey j, Facts f, Set<Display> show) {
        j.observe(f);
        return new View(j, show);
    }

    private static JCheckBox checkbox(Container c, Step step) {
        for (Component child : c.getComponents()) {
            if (child instanceof JCheckBox && step.id.equals(((JCheckBox) child).getActionCommand()))
                return (JCheckBox) child;
            if (child instanceof Container) {
                JCheckBox b = checkbox((Container) child, step);
                if (b != null) return b;
            }
        }
        return null;
    }

    @Test void chapterIndexAndArenaOverlayUseIndependentMeters() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = TestPlayer.arenaJourney();
            Set<Display> show = EnumSet.allOf(Display.class);
            GuidePanel panel = new GuidePanel(DisplaySettings.DEFAULT, (key, action, selecting) -> action.accept(j), ignored -> {});
            panel.onActivate();
            View v = new View(j, show);
            panel.showView("sample", v);
            assertEquals(5, v.meters.size());
            assertEquals("273 / 300", v.meters.get(4).value);
            assertEquals(1, new View(j, Set.of(Display.XP)).meters.size());
            assertTrue(new View(j, Set.of(Display.GP)).meters.isEmpty());
            click(panel, "Show details");
            BufferedImage arena = paint(panel);
            click(panel, "▾");
            BufferedImage chapters = paint(panel);
            for (Section chapter : Route.CHAPTERS.keySet()) {
                assertTrue(Stream.of(panel.getComponents()).filter(JButton.class::isInstance)
                    .map(JButton.class::cast).anyMatch(b -> b.getText().startsWith(chapter.chapterTitle())));
            }
            j.select(Route.lookup("mtaPrayer"));
            Facts prayer = TestPlayer.facts(2764, 3515);
            prayer.xp.put(Skill.PRAYER, 47_000);
            View grail = snapshot(j, prayer, show);
            assertEquals("Prayer 42/43", grail.meters.get(0).label);
            assertEquals("3,339 XP left", grail.meters.get(0).value);
            j.select(Route.lookup("mtaRunes"));
            Facts supply = TestPlayer.facts(2534, 4714);
            for (Counter c : j.selected().counters) supply.readings.put(c, 500);
            View shop = snapshot(j, supply, show);
            assertEquals(3, shop.meters.size());
            assertTrue(new View(j, Set.of(Display.POINTS)).meters.isEmpty());
            if (Boolean.getBoolean("prif.preview")) {
                writePreview("chapters", "CHAPTER INDEX", chapters, "CURRENT STEP", arena,
                    List.of(v, grail, shop));
            }
        });
    }

    @Test void everyCardFitsMeasuredWidth() {
        Facts f = TestPlayer.facts(3302, 3116);
        Journey j = new Journey();
        GuideCard sidebar = GuideCard.sidebar();
        LedgerCard ledger = new LedgerCard(new LedgerIcons(id -> null));
        Stream.concat(Route.MAIN.stream(), Route.EXTRAS.stream()).forEach(s -> {
            j.select(s);
            View v = snapshot(j, f, EnumSet.allOf(Display.class));
            BufferedImage img = sidebar.render(v);
            assertTrue(img.getHeight() < 450, s.id);
            BufferedImage hud = ledger.render(v);
            assertEquals(222, hud.getWidth(), s.id);
            assertTrue(hud.getHeight() < 450, s.id);
            Graphics2D g = img.createGraphics();
            for (String line : CardRenderer.wrap(g.getFontMetrics(Theme.BODY), s.instruction, 191))
                assertTrue(g.getFontMetrics(Theme.BODY).stringWidth(line) <= 191, line);
            g.dispose();
        });
    }

    static void click(GuidePanel p, String label) {
        JButton b = find(p, label);
        assertNotNull(b, label);
        b.doClick(0);
    }

    private static JButton find(Container c, String name) {
        for (Component child : c.getComponents()) {
            if (child instanceof JButton && ((JButton) child).getText().endsWith(name)) return (JButton) child;
            if (child instanceof Container) {
                JButton b = find((Container) child, name);
                if (b != null) return b;
            }
        }
        return null;
    }

    private static void layout(Container c) {
        c.doLayout();
        for (Component child : c.getComponents()) {
            if (child instanceof Container) layout((Container) child);
        }
    }

    static BufferedImage paint(GuidePanel panel) {
        panel.setSize(panel.getPreferredSize());
        layout(panel);
        BufferedImage img = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        panel.printAll(g);
        g.dispose();
        return img;
    }

    private static void wildernessPreview(BufferedImage route, BufferedImage display, View v) {
        Facts f = TestPlayer.facts(3354, 2835);
        f.coins = 110_000;
        f.xp.put(Skill.AGILITY, 95515);
        Journey j = new Journey();
        j.select(Route.lookup("pyramid"));
        View pyramid = snapshot(j, f, v.show);
        f = TestPlayer.facts(3090, 3520);
        f.xp.put(Skill.AGILITY, 320_000);
        f.stored = 3_605_000;
        f.coins = 1_240;
        f.bag = true;
        j.select(Route.lookup("bag"));
        View bag = snapshot(j, f, v.show);
        writePreview("preview", "ROUTE", route, "DISPLAY", display, List.of(v, pyramid, bag));
    }

    private static void writePreview(String name, String leftTitle, BufferedImage left,
                                     String rightTitle, BufferedImage right, List<View> samples) {
        LedgerCard hud = new LedgerCard(new LedgerIcons(id -> null));
        BufferedImage[] overlays = samples.stream().map(hud::render).toArray(BufferedImage[]::new);
        int height = 40;
        for (BufferedImage overlay : overlays) height += overlay.getHeight() + 16;
        int panelHeight = name.equals("preview") ? right.getHeight() + 16 : Math.min(right.getHeight(), 920);
        BufferedImage img = new BufferedImage(782, Math.max(height, 40 + panelHeight), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            Theme.prepare(g);
            g.setColor(new java.awt.Color(0x0D141A));
            g.fillRect(0, 0, img.getWidth(), img.getHeight());
            g.setFont(Theme.SMALL);
            g.setColor(Theme.SOFT);
            g.drawString(leftTitle, 16, 26);
            g.drawString(rightTitle, 256, 26);
            g.drawString("GAME OVERLAY  /  SAMPLE DATA", 498, 26);
            g.drawImage(left, 16, 40, null);
            g.drawImage(right, 256, 40, null);
            int y = 40;
            for (BufferedImage overlay : overlays) {
                g.drawImage(overlay, 498, y, null);
                y += overlay.getHeight() + 16;
            }
        } finally {
            g.dispose();
        }
        try {
            ImageIO.write(img, "png", new File("target/" + name + ".png"));
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
