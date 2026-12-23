import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

// A centered title whose colors slowly move from left to right.
// The colors go from cold blue to warm orange, like the hints in the game.
public class GradientLabel extends JLabel {

    private static final Color FIRST_COLOR = new Color(150, 215, 255);
    private static final Color SECOND_COLOR = new Color(255, 180, 90);

    private static final int FRAME_MILLISECONDS = 40;
    private static final int PIXELS_PER_FRAME = 2;

    // Length of one color change. The colors repeat after two of them.
    private static final int GRADIENT_LENGTH = 220;

    private static final int SIDE_SPACE = 4;
    private static final int SMALLEST_FONT_SIZE = 8;

    private int colorPosition = 0;

    public GradientLabel(String text, Font font) {
        super(text, SwingConstants.CENTER);
        setFont(font);

        Timer timer = new Timer(FRAME_MILLISECONDS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                colorPosition = (colorPosition + PIXELS_PER_FRAME) % (2 * GRADIENT_LENGTH);
                repaint();
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setPaint(new GradientPaint(colorPosition, 0, FIRST_COLOR,
                colorPosition + GRADIENT_LENGTH, 0, SECOND_COLOR, true));
        int baseline = (getHeight() - getFontMetrics(getFont()).getHeight()) / 2
                + getFontMetrics(getFont()).getAscent();
        drawCenteredText(g, getText(), getFont(), getWidth(), baseline);
        g.dispose();
    }

    // Draw one line of text in the middle. Text that is too wide gets a smaller font.
    public static void drawCenteredText(Graphics2D g, String text, Font font, int availableWidth, int baseline) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        FontMetrics metrics = g.getFontMetrics(font);
        // A small space is kept free on both sides, so the first and last letters are not cut off
        while (metrics.stringWidth(text) > availableWidth - 2 * SIDE_SPACE && font.getSize() > SMALLEST_FONT_SIZE) {
            font = font.deriveFont(font.getSize() - 1f);
            metrics = g.getFontMetrics(font);
        }
        g.setFont(font);
        g.drawString(text, (availableWidth - metrics.stringWidth(text)) / 2, baseline);
    }
}
