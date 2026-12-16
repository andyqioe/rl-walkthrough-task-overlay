package com.prifguide.render;

import com.prifguide.route.Facts;
import com.prifguide.route.Journey;
import com.prifguide.route.JourneyTest;
import com.prifguide.route.Route;
import com.prifguide.route.Step;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import net.runelite.api.Skill;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuidePanelTest {
    @Test void visibilityAndGoalMetersAreIndependent() {
        Journey j = new Journey();
        j.select(Route.lookup("laps"));
        Facts f = JourneyTest.facts(3004, 3937);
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
        Facts f = JourneyTest.facts(3139, 3634);
        f.stored = 10_000_000;
        f.coins = 0;
        f.xp.put(Skill.AGILITY, 737627);
        View v = snapshot(j, f, EnumSet.allOf(Display.class));
        assertEquals(0.5, v.meters.get(1).fraction);
    }

    @Test void inactivePanelDefersChangesAndEditsTheLatestCharacterOnActivation() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            Facts f = JourneyTest.facts(3090, 3475);
            Set<Display> show = EnumSet.allOf(Display.class);
            AtomicReference<String> edited = new AtomicReference<>();
            GuidePanel panel = new GuidePanel(show, (key, action) -> edited.set(key), ignored -> {});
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
            GuidePanel panel = new GuidePanel(EnumSet.allOf(Display.class), (key, action) -> {}, saved::set);
            panel.onActivate();
            click(panel, "Display");
            panel.setVisibility(Set.of(Display.HUD));
            assertNull(saved.get());
            assertTrue(find(panel, Display.HUD.label).getText().contains("✓"));
            assertFalse(find(panel, Display.XP.label).getText().contains("✓"));
            click(panel, Display.XP.label);
            assertEquals(Set.of(Display.HUD, Display.XP), saved.get());
            panel.onDeactivate();
            panel.setVisibility(Set.of(Display.MINIMAP));
            panel.onActivate();
            click(panel, Display.GP.label);
            assertEquals(Set.of(Display.MINIMAP, Display.GP), saved.get());
        });
    }

    @Test void unchangedCardsSurviveIdleTicksButProgressUpdatesThem() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            j.select(Route.lookup("laps"));
            Facts f = JourneyTest.facts(3004, 3937);
            f.wild = f.paid = f.open = true;
            Set<Display> show = EnumSet.allOf(Display.class);
            GuidePanel panel = new GuidePanel(show, (key, action) -> action.accept(j), ignored -> {});
            panel.onActivate();
            View first = snapshot(j, f, show);
            panel.showView("test", first);
            JLabel card = Stream.of(panel.getComponents()).filter(JLabel.class::isInstance)
                .map(JLabel.class::cast).filter(c -> c.getIcon() != null).findFirst().orElseThrow();
            var icon = card.getIcon();
            j.setFinished(Route.lookup("plan"), true);
            View idle = snapshot(j, f, show);
            panel.showView("test", idle);
            assertSame(icon, card.getIcon());
            assertTrue(idle.sameCard(first, false));
            show.remove(Display.INSTRUCTION);
            View withoutText = snapshot(j, f, show);
            assertFalse(withoutText.sameCard(first, false));
            assertTrue(withoutText.sameCard(first, true));
            click(panel, "Display");
            JButton setting = find(panel, Display.XP.label);
            j.setTarget(150);
            j.adjust(1);
            View progressed = snapshot(j, f, show);
            panel.showView("test", progressed);
            assertSame(setting, find(panel, Display.XP.label));
            assertSame(icon, card.getIcon());
            assertFalse(progressed.sameCard(withoutText, false));
            click(panel, "Route");
            assertNotSame(icon, card.getIcon());
        });
    }

    @Test void exerciseRealSidebarControlsAndRender() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            Set<Display> show = EnumSet.allOf(Display.class);
            AtomicReference<Set<Display>> visible = new AtomicReference<>(show);
            GuidePanel panel = new GuidePanel(show, (key, action) -> action.accept(j), visible::set);
            panel.onActivate();
            Facts f = JourneyTest.facts(3005, 3958);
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
            View v = new View(f, j, JourneyTest.step("laps", f), show);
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
            if (Boolean.getBoolean("prif.preview")) preview(route, display, v);
        });
    }

    @Test void everySidebarCheckboxCanFinishAndReopenItsOwnStep() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AtomicReference<Journey> current = new AtomicReference<>(new Journey());
            Set<Display> show = EnumSet.allOf(Display.class);
            GuidePanel panel = new GuidePanel(show, (key, action) -> action.accept(current.get()), ignored -> {});
            panel.onActivate();
            Facts f = JourneyTest.facts(3090, 3475);
            f.coins = 0;
            for (boolean checked : new boolean[]{true, false}) {
                for (var list : java.util.List.of(Route.MAIN, Route.EXTRAS)) {
                    panel.showView("test", snapshot(current.get(), f, show));
                    click(panel, list == Route.MAIN ? "Route" : "Extras");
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
                        panel.showView("test", snapshot(restored, f, show));
                        assertEquals(checked, checkbox(panel, step).isSelected(), step.id);
                    }
                }
            }
            assertTrue(current.get().done().isEmpty());
        });
    }

    @Test void activeStepCanBeReopenedWithFinishedTasksHidden() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Journey j = new Journey();
            j.select(Route.lookup("goal"));
            Facts f = JourneyTest.facts(3090, 3475);
            Set<Display> show = EnumSet.allOf(Display.class);
            show.remove(Display.CHECKED);
            GuidePanel panel = new GuidePanel(show, (key, action) -> action.accept(j), ignored -> {});
            panel.onActivate();
            panel.showView("test", snapshot(j, f, show));
            click(panel, "Mark finished");
            j.observe(f);
            panel.showView("test", snapshot(j, f, show));
            assertTrue(checkbox(panel, j.selected()).isSelected());
            click(panel, "Mark unfinished");
            f.xp.put(Skill.AGILITY, 737627);
            f.stored = 10_000_000;
            j.observe(f);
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
        return new View(f, j, JourneyTest.step(j.selected().id, f), show);
    }

    private static JCheckBox checkbox(Container c, Step step) {
        for (Component child : c.getComponents()) {
            if (child instanceof JCheckBox && step.title.equals(child.getAccessibleContext().getAccessibleName()))
                return (JCheckBox) child;
            if (child instanceof Container) {
                JCheckBox b = checkbox((Container) child, step);
                if (b != null) return b;
            }
        }
        return null;
    }

    @Test void everyCardFitsMeasuredWidth() {
        Facts f = JourneyTest.facts(3302, 3116);
        Journey j = new Journey();
        Stream.concat(Route.MAIN.stream(), Route.EXTRAS.stream()).forEach(s -> {
            j.select(s);
            View v = new View(f, j, s, EnumSet.allOf(Display.class));
            BufferedImage img = Art.render(v, 213, true);
            assertTrue(img.getHeight() < 450, s.id);
            Graphics2D g = img.createGraphics();
            for (String line : Art.wrap(g.getFontMetrics(Art.BODY), s.instruction, 191))
                assertTrue(g.getFontMetrics(Art.BODY).stringWidth(line) <= 191, line);
            g.dispose();
        });
    }

    private static void click(GuidePanel p, String label) {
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

    private static BufferedImage paint(GuidePanel panel) {
        panel.setSize(panel.getPreferredSize());
        layout(panel);
        BufferedImage img = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        panel.printAll(g);
        g.dispose();
        return img;
    }

    private static void preview(BufferedImage route, BufferedImage display, View v) {
        BufferedImage img = new BufferedImage(782, 795, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Art.prepare(g);
        g.setColor(new java.awt.Color(0x0D141A));
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.setFont(Art.SMALL);
        g.setColor(Art.SOFT);
        g.drawString("ROUTE", 16, 26);
        g.drawString("DISPLAY", 256, 26);
        g.drawString("GAME OVERLAY  /  SAMPLE DATA", 498, 26);
        g.drawImage(route, 16, 40, null);
        g.drawImage(display, 256, 40, null);
        g.drawImage(Art.render(v, 264, false), 498, 40, null);
        Facts f = JourneyTest.facts(3354, 2835);
        f.coins = 110_000;
        f.xp.put(Skill.AGILITY, 95515);
        Journey j = new Journey();
        j.select(Route.lookup("pyramid"));
        g.drawImage(Art.render(new View(f, j, JourneyTest.step("pyramid", f), v.show), 264, false), 498, 328, null);
        f.point = new net.runelite.api.coords.WorldPoint(3090, 3520, 0);
        f.xp.put(Skill.AGILITY, 320_000);
        f.stored = 3_605_000;
        f.coins = 1_240;
        f.bag = true;
        j.select(Route.lookup("bag"));
        g.drawImage(Art.render(new View(f, j, JourneyTest.step("bag", f), v.show), 264, false), 498, 548, null);
        g.dispose();
        try {
            ImageIO.write(img, "png", new File("target/preview.png"));
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
