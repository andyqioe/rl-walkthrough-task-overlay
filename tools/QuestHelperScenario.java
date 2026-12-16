import com.prifguide.quest.QuestGuidance;
import com.prifguide.quest.QuestHelperReader;
import com.questhelper.QuestHelperPlugin;
import com.questhelper.helpers.quests.cooksassistant.CooksAssistant;
import com.questhelper.questhelpers.QuestHelper;
import com.questhelper.questinfo.QuestHelperQuest;
import com.questhelper.steps.ConditionalStep;
import com.questhelper.steps.DetailedQuestStep;
import com.questhelper.steps.QuestStep;
import java.util.concurrent.Callable;
import net.runelite.api.coords.WorldPoint;
import static org.junit.jupiter.api.Assertions.*;

/** Loaded with the installed Hub JAR. Simulate selection without starting a game client. */
public final class QuestHelperScenario extends QuestHelperPlugin implements Callable<Void> {
    private static final class Quest extends CooksAssistant {
        QuestStep root;
        @Override public QuestStep getCurrentStep() { return root; }
    }

    private static final class Active extends ConditionalStep {
        Active(Quest quest, QuestStep leaf) {
            super(quest, leaf);
            currentStep = leaf;
            started = true;
        }
    }

    private Quest selected;
    @Override public QuestHelper getSelectedQuest() { return selected; }

    @Override public Void call() throws Exception {
        assertNotSame(QuestHelperPlugin.class.getClassLoader(), QuestHelperReader.class.getClassLoader());
        selected = new Quest();
        selected.setQuest(QuestHelperQuest.COOKS_ASSISTANT);
        selected.loadSteps();
        int count = 0;
        for (var panel : selected.getPanels()) {
            for (QuestStep step : panel.getSteps()) {
                selected.root = new Active(selected, step);
                QuestGuidance guidance = QuestHelperReader.read(this);
                assertNotNull(guidance);
                assertEquals(selected.getDisplayedQuestName(), guidance.name);
                assertEquals(String.join(" ", step.getText()), guidance.instruction);
                assertEquals(((DetailedQuestStep) step).getDefinedPoint().getWorldPoint(), guidance.waypoint.tile);
                count++;
            }
        }
        assertEquals(11, count);

        DetailedQuestStep dialog = new DetailedQuestStep(selected, "Read the dialogue.");
        selected.root = dialog;
        dialog.setOverlayText("Talk to the <col=ff0000>Cook</col>.");
        QuestGuidance guidance = QuestHelperReader.read(this);
        assertEquals("Talk to the Cook.", guidance.instruction);
        assertNull(guidance.waypoint);

        WorldPoint kitchen = new WorldPoint(3206, 3214, 0);
        dialog.setWorldPoint(kitchen);
        assertEquals(kitchen, QuestHelperReader.read(this).waypoint.tile);
        selected = null;
        assertNull(QuestHelperReader.read(this));
        return null;
    }
}
