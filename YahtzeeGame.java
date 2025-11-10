import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.bundle.LanternaThemes;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.swing.AWTTerminalFontConfiguration;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFontConfiguration;

public class YahtzeeGame {
    private final List<Die> dice = new ArrayList<>();
    private final List<CheckBox> holds = new ArrayList<>();

    private final List<Label> dieLabels = new ArrayList<>();

    // Interactive score table (right side)
    private final Table<String> scoreTable = new Table<>("Category", "Score");

    // Categories for the score table
    private static final String[] CATEGORIES = {
            "Ones", "Twos", "Threes", "Fours", "Fives", "Sixes",
            "Three of a Kind", "Four of a Kind", "Full House",
            "Small Straight", "Large Straight", "Yahtzee", "Chance"
    };

    public YahtzeeGame(int diceCount) {
        for (int i = 0; i < diceCount; i++) {
            Die die = new Die();
            dice.add(die);
            holds.add(new CheckBox(""));

            Label dieLabel = new Label("" + die.getValue());
            dieLabels.add(dieLabel);
        }
        refreshLabels();
    }   
    
    private void refreshLabels() {
        for (int i = 0; i < dice.size(); i++) {
            Die die = dice.get(i);
            Label label = dieLabels.get(i);
            // assuming Die has getDieFace() that returns ⚀–⚅; otherwise use getValue()
            label.setText(" " + die.getDieFace());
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

        // Font config (Windows Swing terminal): adjust size as you like
        AWTTerminalFontConfiguration fontConfig =
                SwingTerminalFontConfiguration.getDefaultOfSize(36);
        factory.setTerminalEmulatorFontConfiguration(fontConfig);

        Screen screen = factory.createScreen();
        screen.startScreen();

        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen);
        gui.setTheme(LanternaThemes.getRegisteredTheme("businessmachine"));
        gui.setTheme(LanternaThemes.getRegisteredTheme("conqueror"));
        gui.setTheme(LanternaThemes.getRegisteredTheme("defrost"));
        
        // Make a window that catches Enter and applies score when the table has focus
        BasicWindow window = new BasicWindow("Yahtzee") {
            @Override
            public boolean handleInput(KeyStroke key) {
                if (key.getKeyType() == KeyType.Enter &&
                        getFocusedInteractable() == scoreTable) {
                    scoreSelectedCategory();
                    return true; // consume it
                }
                return super.handleInput(key);
            }
        };

        // Root layout: horizontal split (left = dice, right = scorecard)
        Panel root = new Panel(new LinearLayout(Direction.HORIZONTAL));

        // ---------------- LEFT: Dice / controls ----------------
        Panel leftPanel = new Panel(new LinearLayout(Direction.VERTICAL));

        // Dice labels & holds side-by-side
        Panel diceAndHolds = new Panel(new GridLayout(2));
        for (int i = 0; i < dice.size(); i++) {
            diceAndHolds.addComponent(dieLabels.get(i)); // column 0
            diceAndHolds.addComponent(holds.get(i));     // column 1
        }
        leftPanel.addComponent(diceAndHolds);

        Button rollButton = new Button(" Roll", this::rollUnheldDice);
        Button exitButton = new Button(" Exit", this::closeWindowSafely);

        leftPanel.addComponent(rollButton);
        leftPanel.addComponent(exitButton);

        // ---------------- RIGHT: Scorecard (interactive table) ----------------
        Panel scorecardPanel = createScorecardPanel();

        // Add both to root, with borders
        root.addComponent(leftPanel.withBorder(Borders.singleLine("Dice")));
        root.addComponent(scorecardPanel.withBorder(Borders.doubleLineBevel("Scorecard")));

        window.setComponent(root);

        try {
            gui.addWindowAndWait(window);
        } finally {
            screen.stopScreen();
        }
    }

    private void closeWindowSafely() {
        // in this simple app, we just let the main window close
        // (if you stored a reference to the window, you could call window.close() here)
        System.exit(0);
    }

    private Panel createScorecardPanel() {
        // Fill table once
        if (scoreTable.getTableModel().getRowCount() == 0) {
            for (String cat : CATEGORIES) {
                scoreTable.getTableModel().addRow(cat, "");
            }
            scoreTable.setSelectedRow(0); // start on first row
        }

        Panel scorePanel = new Panel(new LinearLayout(Direction.VERTICAL));
        scorePanel.addComponent(scoreTable);
        return scorePanel;
    }

    // Called when Enter is pressed while the table has focus
    private void scoreSelectedCategory() {
        int row = scoreTable.getSelectedRow();
        if (row < 0) {
            return; // nothing selected
        }

        String category = scoreTable.getTableModel().getRow(row).get(0);
        int score = computeScoreForCategory(category);

        scoreTable.getTableModel().setCell(1, row, Integer.toString(score));
    }

    // 🔧 Placeholder scoring: right now, just sum of all dice.
    // You can replace this with real Yahtzee scoring based on the category.
    private int computeScoreForCategory(String category) {
    	    // placeholder which does the same thing for each category for now.
        int sum = 0;
        for (Die d : dice) {
            sum += d.getValue();
        }
        return sum;
    }

    public static void main(String[] args) throws IOException {
        new YahtzeeGame(5).runUi();
    }
}
