import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JTextField;

// A text field with round ends and a see-through background.
// It has a blue outline while the user is typing in it.
public class RoundedTextField extends JTextField {

    private static final Color FILL_COLOR = new Color(255, 255, 255, 30);
    private static final Color DISABLED_FILL_COLOR = new Color(255, 255, 255, 12);
    private static final Color OUTLINE_COLOR = new Color(255, 255, 255, 90);
    private static final Color FOCUS_COLOR = new Color(90, 165, 255);
    private static final Color SELECTION_COLOR = new Color(0, 95, 235);
    private static final Color DISABLED_TEXT_COLOR = new Color(150, 150, 175);

    public RoundedTextField(String text, int columns) {
        super(text, columns);
        setOpaque(false);
        setCaretColor(Color.WHITE);
        setSelectionColor(SELECTION_COLOR);
        setSelectedTextColor(Color.WHITE);
        setDisabledTextColor(DISABLED_TEXT_COLOR);
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth() - 3;
        int height = getHeight() - 3;
        g.setColor(isEnabled() ? FILL_COLOR : DISABLED_FILL_COLOR);
        g.fillRoundRect(1, 1, width, height, height, height);
        g.setColor(isFocusOwner() ? FOCUS_COLOR : OUTLINE_COLOR);
        g.setStroke(new BasicStroke(isFocusOwner() ? 2 : 1));
        g.drawRoundRect(1, 1, width, height, height, height);
        g.dispose();

        // Draw the text and the cursor on top
        super.paintComponent(graphics);
    }
}
