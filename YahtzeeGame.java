import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;

// font config imports
import com.googlecode.lanterna.terminal.swing.AWTTerminalFontConfiguration;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFontConfiguration;

public class YahtzeeGame {
    private final List<Die> dice = new ArrayList<>();
    private final List<CheckBox> holds = new ArrayList<>();
    private final Label diceValues = new Label("");

    private final List<Label> dieLabels = new ArrayList<>();
    private final List<Label> scoreLabels = new ArrayList<>();

    public YahtzeeGame(int diceCount) {
        for (int i = 0; i < diceCount; i++) {
            Die die = new Die();
            dice.add(die);
            holds.add(new CheckBox("Hold " + (i + 1)));

            Label dieLabel = new Label("Die " + (i + 1) + ": " + die.getValue());
            dieLabels.add(dieLabel);
        }
        refreshLabels();
    }

    private void refreshLabels() {
        for (int i = 0; i < dice.size(); i++) {
            Die die = dice.get(i);
            Label label = dieLabels.get(i);
            label.setText("Die " + (i + 1) + ": " + die.getDieFace());
        }
    }

    private void rollUnheldDice() {
        for (int i = 0; i < dice.size(); i++) {
            if (!holds.get(i).isChecked()) {
                dice.get(i).roll();
            }
        }
        refreshLabels();
    }

    public void runUi() throws IOException {
        DefaultTerminalFactory factory = new DefaultTerminalFactory();

        // ✅ This reliably changes the font size on the Swing terminal (Windows)
        AWTTerminalFontConfiguration fontConfig =
                SwingTerminalFontConfiguration.getDefaultOfSize(48); // try 22–30
        factory.setTerminalEmulatorFontConfiguration(fontConfig);

        // Create screen AFTER setting font config
        Screen screen = factory.createScreen();
        screen.startScreen();

        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen);
        BasicWindow window = new BasicWindow("Lanterna Yahtzee Demo");

        // Root layout: horizontal split (left = dice, right = scorecard)
        Panel root = new Panel(new LinearLayout(Direction.HORIZONTAL));

        // ---------------- LEFT: Dice / controls ----------------
        Panel leftPanel = new Panel();

        Panel diceAndHolds = new Panel(new GridLayout(2));
        for (int i = 0; i < dice.size(); i++) {
            diceAndHolds.addComponent(dieLabels.get(i)); // column 0
            diceAndHolds.addComponent(holds.get(i));     // column 1
        }
        leftPanel.addComponent(diceAndHolds);

        Button rollButton = new Button("Roll Unheld Dice", this::rollUnheldDice);
        Button exitButton = new Button("Exit", window::close);

        leftPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        leftPanel.addComponent(rollButton);
        leftPanel.addComponent(exitButton);

        // ---------------- RIGHT: Scorecard ----------------
        Panel scorecardPanel = createScorecardPanel();

        root.addComponent(leftPanel.withBorder(Borders.singleLine("Dice")));
        root.addComponent(scorecardPanel.withBorder(Borders.doubleLineBevel("Scorecard")));

        window.setComponent(root);
     // After you've created gui and window:
        gui.getGUIThread().invokeLater(() -> {
            window.addWindowListener(new WindowListenerAdapter() {
                @Override
                public void onUnhandledInput(Window basePane, KeyStroke keyStroke, AtomicBoolean hasBeenHandled) {
                    switch (keyStroke.getKeyType()) {
                        case Character:
                            if (keyStroke.getCharacter() == 'r' || keyStroke.getCharacter() == 'R') {
                                rollUnheldDice();
                                hasBeenHandled.set(true);
                            }
                            break;
                        default:
                            break;
                    }
                }
            });
        });

        try {
            gui.addWindowAndWait(window);
        } finally {
            screen.stopScreen();
        }
    }

    private Panel createScorecardPanel() {
        Panel scorePanel = new Panel();
        scorePanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));

        Panel grid = new Panel(new GridLayout(2));

        String[] categories = {
            "Ones", "Twos", "Threes", "Fours", "Fives", "Sixes",
            "Three of a Kind", "Four of a Kind", "Full House",
            "Small Straight", "Large Straight", "Yahtzee", "Chance"
        };

        for (String cat : categories) {
            grid.addComponent(new Label(cat));
            Label scoreLabel = new Label("0");
            scoreLabels.add(scoreLabel);
            grid.addComponent(scoreLabel);
        }

        scorePanel.addComponent(grid);
        return scorePanel;
    }

    public static void main(String[] args) throws IOException {
        new YahtzeeGame(5).runUi();
    }
}
