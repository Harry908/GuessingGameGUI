import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JTextField;

// A text field with round ends and a see-through white background.
// It has a blue outline while the user is typing in it.
public class RoundedTextField extends JTextField {

    private static final Color FILL_COLOR = new Color(255, 255, 255, 170);
    private static final Color DISABLED_FILL_COLOR = new Color(255, 255, 255, 70);
    private static final Color OUTLINE_COLOR = new Color(90, 90, 130, 130);
    private static final Color FOCUS_COLOR = new Color(0, 95, 235);

    public RoundedTextField(String text, int columns) {
        super(text, columns);
        setOpaque(false);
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
