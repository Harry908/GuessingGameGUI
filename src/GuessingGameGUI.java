import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

// Swing window for the number guessing game.
// The window has two screens (cards): a setup screen and a game screen.
// All game rules live in GuessingGame; this class only shows things and reads input.
// The glass look is drawn by WallpaperPanel, GlassPanel and GlassButton.
public class GuessingGameGUI {

    // Names of the two screens, used by CardLayout
    private static final String SETUP_SCREEN = "setup";
    private static final String GAME_SCREEN = "game";

    // Assumption: the largest allowed maximum number. This keeps max + 1 safely inside
    // the int range, because GuessingGame calls Random.nextInt(max + 1).
    private static final int LARGEST_MAX_ALLOWED = 1000000000;

    // Fonts and colors used everywhere, so the look stays consistent
    // (Java uses its default font if Segoe UI is not installed)
    private static final Font TITLE_FONT = new Font("Segoe UI Black", Font.PLAIN, 28);
    private static final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    private static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 16);

    // Announcement colors: each headline fades from the first color to the second
    private static final Color WIN_TOP = new Color(255, 230, 110);
    private static final Color WIN_BOTTOM = new Color(90, 235, 150);
    private static final Color LOSE_TOP = new Color(255, 150, 160);
    private static final Color LOSE_BOTTOM = new Color(255, 70, 100);
    private static final Color WARMER_TOP = new Color(255, 200, 90);
    private static final Color WARMER_BOTTOM = new Color(255, 105, 70);
    private static final Color COLDER_TOP = new Color(170, 235, 255);
    private static final Color COLDER_BOTTOM = new Color(80, 150, 255);
    private static final Color MISTAKE_TOP = new Color(255, 235, 130);
    private static final Color MISTAKE_BOTTOM = new Color(255, 180, 60);
    private static final Color NEUTRAL_TOP = new Color(255, 255, 255);
    private static final Color NEUTRAL_BOTTOM = new Color(190, 180, 255);

    private static final Color TEXT_COLOR = new Color(240, 240, 250);

    // The model: a new GuessingGame object is created for every game
    private GuessingGame game;

    // Window parts
    private JFrame frame;
    private CardLayout cardLayout;
    private WallpaperPanel wallpaper;
    private ConfettiPane confettiPane;

    // Setup screen parts
    private JTextField maxField;
    private JTextField guessesAllowedField;
    private AnnouncementLabel setupMessageLabel;
    private JButton startButton;

    // Game screen parts
    private JLabel rangeLabel;
    private JLabel guessesUsedLabel;
    private JLabel guessesLeftLabel;
    private JTextField guessField;
    private JButton guessButton;
    private AnnouncementLabel hintLabel;
    private HeatBar heatBar;
    private DefaultListModel<String> historyModel;
    private JList<String> historyList;
    private JButton playAgainButton;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new GuessingGameGUI().start();
            }
        });
    }

    // Build the window and show it
    private void start() {
        frame = new JFrame("Number Guessing Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        wallpaper = new WallpaperPanel();
        wallpaper.setLayout(cardLayout);
        wallpaper.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        wallpaper.add(buildSetupScreen(), SETUP_SCREEN);
        wallpaper.add(buildGameScreen(), GAME_SCREEN);

        frame.setContentPane(wallpaper);

        // The glass pane is a layer that Swing keeps above everything else in the window
        confettiPane = new ConfettiPane();
        frame.setGlassPane(confettiPane);

        frame.setSize(520, 740);
        frame.setMinimumSize(new Dimension(480, 680));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        showSetupScreen();
    }

    // ------------------------------------------------------------------
    // GUI construction
    // ------------------------------------------------------------------

    private JPanel buildSetupScreen() {
        JPanel panel = new GlassPanel(wallpaper, new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 2;
        c.insets = new Insets(8, 0, 8, 0);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new GradientLabel("Number Guessing Game", TITLE_FONT);
        c.gridy = 0;
        panel.add(title, c);

        JLabel intro = new JLabel(
                "<html><div style='text-align:center'>The computer picks a secret number between 0 and the maximum you choose. "
                        + "Try to find it before your guesses run out.</div></html>",
                SwingConstants.CENTER);
        intro.setFont(NORMAL_FONT);
        intro.setForeground(TEXT_COLOR);
        c.gridy = 1;
        c.insets = new Insets(8, 0, 24, 0);
        panel.add(intro, c);

        // One row per setting: label on the left, text field on the right
        c.gridwidth = 1;
        c.insets = new Insets(8, 0, 8, 12);

        c.gridy = 2;
        c.gridx = 0;
        c.weightx = 0;
        panel.add(makeLabel("Maximum number:"), c);
        maxField = makeTextField("10");
        c.gridx = 1;
        c.weightx = 1;
        panel.add(maxField, c);

        c.gridy = 3;
        c.gridx = 0;
        c.weightx = 0;
        panel.add(makeLabel("Guesses allowed:"), c);
        guessesAllowedField = makeTextField("5");
        c.gridx = 1;
        c.weightx = 1;
        panel.add(guessesAllowedField, c);

        setupMessageLabel = new AnnouncementLabel();
        c.gridy = 4;
        c.gridx = 0;
        c.gridwidth = 2;
        c.insets = new Insets(12, 0, 12, 0);
        panel.add(setupMessageLabel, c);

        startButton = makeButton("Start Game", true);
        c.gridy = 5;
        c.insets = new Insets(8, 60, 8, 60);
        panel.add(startButton, c);

        JButton quitButton = makeButton("Quit", false);
        c.gridy = 6;
        panel.add(quitButton, c);

        // Start Game by button, or by pressing Enter in either field
        ActionListener startListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleStartGame();
            }
        };
        startButton.addActionListener(startListener);
        maxField.addActionListener(startListener);
        guessesAllowedField.addActionListener(startListener);
        quitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleQuit();
            }
        });

        return panel;
    }

    private JPanel buildGameScreen() {
        JPanel panel = new GlassPanel(wallpaper, new BorderLayout(0, 12));

        // Top: range and guess counters
        JPanel top = makeClearPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(2, 0, 2, 0);

        rangeLabel = new GradientLabel(" ", TITLE_FONT);
        c.gridy = 0;
        top.add(rangeLabel, c);

        guessesUsedLabel = makeLabel(" ");
        guessesUsedLabel.setHorizontalAlignment(SwingConstants.CENTER);
        c.gridy = 1;
        top.add(guessesUsedLabel, c);

        guessesLeftLabel = makeLabel(" ");
        guessesLeftLabel.setHorizontalAlignment(SwingConstants.CENTER);
        guessesLeftLabel.setFont(BOLD_FONT);
        c.gridy = 2;
        top.add(guessesLeftLabel, c);
        panel.add(top, BorderLayout.NORTH);

        // Middle: guess input, hint text, history list
        JPanel middle = makeClearPanel(new BorderLayout(0, 10));

        JPanel inputRow = makeClearPanel(new BorderLayout(8, 0));
        guessField = makeTextField("");
        guessButton = makeButton("Guess", true);
        inputRow.add(guessField, BorderLayout.CENTER);
        inputRow.add(guessButton, BorderLayout.EAST);

        hintLabel = new AnnouncementLabel();

        JPanel inputAndHint = makeClearPanel(new BorderLayout(0, 8));
        inputAndHint.add(inputRow, BorderLayout.NORTH);
        inputAndHint.add(hintLabel, BorderLayout.CENTER);
        inputAndHint.add(buildHeatRow(), BorderLayout.SOUTH);
        middle.add(inputAndHint, BorderLayout.NORTH);

        historyModel = new DefaultListModel<String>();
        JPanel history = makeClearPanel(new BorderLayout(0, 6));
        JLabel historyTitle = makeLabel("Guess history");
        historyTitle.setFont(BOLD_FONT);
        history.add(historyTitle, BorderLayout.NORTH);
        history.add(buildHistoryList(), BorderLayout.CENTER);
        middle.add(history, BorderLayout.CENTER);
        panel.add(middle, BorderLayout.CENTER);

        // Bottom: Play again (only after the game ends) and Quit
        JPanel bottom = makeClearPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        playAgainButton = makeButton("Play again", true);
        JButton quitButton = makeButton("Quit", false);
        bottom.add(playAgainButton);
        bottom.add(quitButton);
        panel.add(bottom, BorderLayout.SOUTH);

        // Guess by button, or by pressing Enter in the guess field
        ActionListener guessListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleGuess();
            }
        };
        guessButton.addActionListener(guessListener);
        guessField.addActionListener(guessListener);
        playAgainButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showSetupScreen();
            }
        });
        quitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleQuit();
            }
        });

        return panel;
    }

    // The heat bar with a word on each side
    private JPanel buildHeatRow() {
        JLabel coldLabel = makeLabel("Cold");
        coldLabel.setForeground(COLDER_TOP);
        JLabel hotLabel = makeLabel("Hot");
        hotLabel.setForeground(WARMER_BOTTOM);
        heatBar = new HeatBar();

        JPanel row = makeClearPanel(new BorderLayout(10, 0));
        row.add(coldLabel, BorderLayout.WEST);
        row.add(heatBar, BorderLayout.CENTER);
        row.add(hotLabel, BorderLayout.EAST);
        return row;
    }

    // The list, its rows and the scroll area are all see-through, so the glass shows behind them
    private JScrollPane buildHistoryList() {
        DefaultListCellRenderer rowRenderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                // Always draw rows as not selected, because selecting a row does nothing here
                super.getListCellRendererComponent(list, value, index, false, false);
                setForeground(colorForHistoryRow(value.toString()));
                setOpaque(false);
                return this;
            }
        };

        historyList = new JList<String>(historyModel);
        historyList.setFont(NORMAL_FONT);
        historyList.setFocusable(false);
        historyList.setCellRenderer(rowRenderer);
        historyList.setFixedCellHeight(28);
        historyList.setOpaque(false);

        JScrollPane scroll = new JScrollPane(historyList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        // Redraw everything while scrolling; the faster default leaves marks on see-through lists
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scroll.getVerticalScrollBar().setOpaque(false);
        return scroll;
    }

    // A panel without its own background, used only to arrange parts on the glass
    private JPanel makeClearPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(NORMAL_FONT);
        label.setForeground(TEXT_COLOR);
        return label;
    }

    private JTextField makeTextField(String text) {
        JTextField field = new RoundedTextField(text, 8);
        field.setFont(NORMAL_FONT);
        field.setForeground(TEXT_COLOR);
        field.setHorizontalAlignment(JTextField.CENTER);
        return field;
    }

    private JButton makeButton(String text, boolean mainButton) {
        JButton button = new GlassButton(wallpaper, text, mainButton);
        button.setFont(BOLD_FONT);
        return button;
    }

    // ------------------------------------------------------------------
    // Event handling
    // ------------------------------------------------------------------

    // Go back to the setup screen, keeping the last settings in the fields
    private void showSetupScreen() {
        confettiPane.stop();
        setupMessageLabel.clear();
        cardLayout.show(wallpaper, SETUP_SCREEN);
        frame.getRootPane().setDefaultButton(startButton);
        maxField.requestFocusInWindow();
        maxField.selectAll();
    }

    // Read and check the setup values, then start a new game
    private void handleStartGame() {
        int max;
        int guessesAllowed;
        try {
            max = Integer.parseInt(maxField.getText().trim());
        } catch (NumberFormatException e) {
            showMistake(setupMessageLabel, "Maximum number must be a whole number, for example 10.");
            return;
        }
        try {
            guessesAllowed = Integer.parseInt(guessesAllowedField.getText().trim());
        } catch (NumberFormatException e) {
            showMistake(setupMessageLabel, "Guesses allowed must be a whole number, for example 5.");
            return;
        }

        // A negative max would make Random.nextInt throw an exception
        if (max < 0 || max > LARGEST_MAX_ALLOWED) {
            showMistake(setupMessageLabel, "Maximum number must be between 0 and " + LARGEST_MAX_ALLOWED + ".");
            return;
        }
        // GuessingGame would still allow one guess for 0 or less, so we require at least 1 here
        if (guessesAllowed < 1) {
            showMistake(setupMessageLabel, "Guesses allowed must be 1 or more.");
            return;
        }

        // New object for every game, because max can change between games
        game = new GuessingGame(max);
        game.newGame(guessesAllowed);

        // Reset the game screen
        historyModel.clear();
        hintLabel.clear();
        heatBar.clear();
        rangeLabel.setText("Guess a number from 0 to " + game.getMax());
        guessField.setText("");
        guessField.setEnabled(true);
        guessButton.setEnabled(true);
        playAgainButton.setEnabled(false);
        updateCounters();

        cardLayout.show(wallpaper, GAME_SCREEN);
        frame.getRootPane().setDefaultButton(guessButton);
        guessField.requestFocusInWindow();
    }

    // Read one guess, send it to the game, and show the result
    private void handleGuess() {
        if (game == null || game.isGameOver()) {
            return;
        }

        int guess;
        try {
            guess = Integer.parseInt(guessField.getText().trim());
        } catch (NumberFormatException e) {
            showMistake(hintLabel, "Please type a whole number, for example 7.");
            guessField.selectAll();
            guessField.requestFocusInWindow();
            return;
        }

        int takenBefore = game.getNumGuessesTaken();
        String response = game.guess(guess);

        // GuessingGame does not count out-of-range guesses, so nothing is added to the history
        boolean wasCounted = game.getNumGuessesTaken() > takenBefore;
        if (!wasCounted) {
            showMistake(hintLabel, "The guess must be between 0 and " + game.getMax() + ".");
            guessField.selectAll();
            guessField.requestFocusInWindow();
            return;
        }

        historyModel.addElement(game.getNumGuessesTaken() + ".  " + guess + "  -  " + shortResult(response));
        historyList.ensureIndexIsVisible(historyModel.getSize() - 1);
        updateCounters();

        if (game.isGameOver()) {
            boolean won = response.startsWith("Congratulation");
            if (won) {
                // GuessingGame does not update the differential for a correct guess, so we use 0 here
                heatBar.showDifferential(0, game.getMax());
                int taken = game.getNumGuessesTaken();
                String guessWord = (taken == 1) ? "guess" : "guesses";
                hintLabel.popIn("Congratulations!",
                        "You found " + game.getAnswer() + " in " + taken + " " + guessWord + ".",
                        WIN_TOP, WIN_BOTTOM);
                confettiPane.start();
            } else {
                heatBar.showDifferential(game.getDifferential(), game.getMax());
                hintLabel.shake("Game Over!",
                        "The answer was " + game.getAnswer() + ". You were " + game.getDifferential() + " away.",
                        LOSE_TOP, LOSE_BOTTOM);
            }
            endGame();
        } else {
            // Only the bar is shown during the game: the exact differential would give the answer away
            heatBar.showDifferential(game.getDifferential(), game.getMax());
            showHint(response);
            guessField.setText("");
            guessField.requestFocusInWindow();
        }
    }

    private void handleQuit() {
        frame.dispose();
        System.exit(0);
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    private void showMistake(AnnouncementLabel label, String message) {
        label.shake("Oops!", message, MISTAKE_TOP, MISTAKE_BOTTOM);
    }

    // The first line of the response is the headline ("Too High" or "Too low").
    // The second line ("Getting Warmer" or "Getting Colder") is missing if the distance did not change.
    private void showHint(String response) {
        String[] lines = response.split("\n");
        String headline = lines[0] + "!";
        String detail = "";
        if (lines.length > 1) {
            detail = lines[1];
        }

        if (response.contains("Getting Warmer")) {
            hintLabel.popIn(headline, detail, WARMER_TOP, WARMER_BOTTOM);
        } else if (response.contains("Getting Colder")) {
            hintLabel.popIn(headline, detail, COLDER_TOP, COLDER_BOTTOM);
        } else {
            hintLabel.popIn(headline, detail, NEUTRAL_TOP, NEUTRAL_BOTTOM);
        }
    }

    private void updateCounters() {
        int used = game.getNumGuessesTaken();
        int left = game.getMaxGuessesAllowed() - used;
        guessesUsedLabel.setText("Guesses used: " + used + " of " + game.getMaxGuessesAllowed());
        guessesLeftLabel.setText("Guesses left: " + left);
        // Warn the player when only one guess is left
        guessesLeftLabel.setForeground(left <= 1 ? LOSE_TOP : TEXT_COLOR);
    }

    // Lock the guess input and let the player play again
    private void endGame() {
        guessField.setEnabled(false);
        guessButton.setEnabled(false);
        playAgainButton.setEnabled(true);
        frame.getRootPane().setDefaultButton(playAgainButton);
        playAgainButton.requestFocusInWindow();
    }

    // Only the first line of the response, plus the warmer/colder line if there is one.
    // This keeps the history list short even when the game over message is long.
    private String shortResult(String response) {
        String[] lines = response.split("\n");
        String result = lines[0];
        if (lines.length > 1 && lines[1].startsWith("Getting")) {
            result = result + ", " + lines[1];
        }
        if (response.contains("Game Over")) {
            result = result + "  (last guess)";
        }
        return result;
    }

    // History rows use the same colors as the announcements
    private Color colorForHistoryRow(String row) {
        if (row.contains("Congratulation")) {
            return WIN_BOTTOM;
        }
        if (row.contains("Getting Warmer")) {
            return WARMER_TOP;
        }
        if (row.contains("Getting Colder")) {
            return COLDER_TOP;
        }
        return TEXT_COLOR;
    }
}
