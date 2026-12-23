import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;

// Draws one row of the guess history in three columns: guess, result, warmer or colder.
// Fixed columns make it easy to compare the guesses.
public class GuessRecordRenderer extends JPanel implements ListCellRenderer<GuessRecord> {

    // Wide enough for the largest number that can be guessed
    private static final int GUESS_COLUMN_WIDTH = 112;

    private final Color warmerColor;
    private final Color colderColor;
    private final Color correctColor;
    private final Color textColor;

    private final JLabel guessLabel = new JLabel();
    private final JLabel resultLabel = new JLabel();
    private final JLabel changeLabel = new JLabel("", SwingConstants.RIGHT);

    public GuessRecordRenderer(Font numberFont, Font textFont, Color textColor, Color warmerColor,
            Color colderColor, Color correctColor) {
        super(new BorderLayout());
        this.textColor = textColor;
        this.warmerColor = warmerColor;
        this.colderColor = colderColor;
        this.correctColor = correctColor;

        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
        guessLabel.setFont(numberFont);
        guessLabel.setPreferredSize(new Dimension(GUESS_COLUMN_WIDTH, 0));
        resultLabel.setFont(textFont);
        resultLabel.setForeground(textColor);
        changeLabel.setFont(textFont);
        add(guessLabel, BorderLayout.WEST);
        add(resultLabel, BorderLayout.CENTER);
        add(changeLabel, BorderLayout.EAST);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends GuessRecord> list, GuessRecord record,
            int index, boolean isSelected, boolean cellHasFocus) {
        Color color = textColor;
        if (record.getChange().equals("Warmer")) {
            color = warmerColor;
        } else if (record.getChange().equals("Colder")) {
            color = colderColor;
        } else if (record.getResult().equals("Correct")) {
            color = correctColor;
        }

        guessLabel.setText(String.valueOf(record.getGuess()));
        guessLabel.setForeground(color);
        resultLabel.setText(record.getResult());
        changeLabel.setText(record.getChange());
        changeLabel.setForeground(color);
        return this;
    }
}
