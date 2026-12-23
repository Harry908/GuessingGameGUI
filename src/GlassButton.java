import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JButton;

// A pill-shaped glass button. A main button is blue, any other button is clear.
public class GlassButton extends JButton {

    private static final int SHADOW_SIZE = 4;

    // Larger than any button is tall, so the ends are always fully round
    private static final int CORNER_RADIUS = 100;

    private static final Color MAIN_TINT = new Color(0, 95, 235, 215);
    private static final Color CLEAR_TINT = new Color(75, 75, 105, 160);
    private static final Color DISABLED_TINT = new Color(30, 30, 50, 190);
    private static final Color NORMAL_TEXT = new Color(240, 240, 250);
    private static final Color DISABLED_TEXT = new Color(150, 150, 175);
    private static final Color HOVER_LIGHT = new Color(255, 255, 255, 30);
    private static final Color PRESSED_SHADE = new Color(0, 0, 40, 45);

    private final boolean mainButton;
    private final GlassPainter glassPainter;

    public GlassButton(WallpaperPanel wallpaper, String text, boolean mainButton) {
        super(text);
        this.mainButton = mainButton;
        this.glassPainter = new GlassPainter(wallpaper, CORNER_RADIUS, SHADOW_SIZE);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metrics = getFontMetrics(getFont());
        return new Dimension(metrics.stringWidth(getText()) + 56, metrics.getHeight() + 26);
    }

    // Never let the layout squash the button
    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Color tint = CLEAR_TINT;
        Color textColor = NORMAL_TEXT;
        if (!isEnabled()) {
            tint = DISABLED_TINT;
            textColor = DISABLED_TEXT;
        } else if (mainButton) {
            tint = MAIN_TINT;
            textColor = Color.WHITE;
        }
        glassPainter.paint(graphics, this, tint);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth() - 2 * SHADOW_SIZE;
        int height = getHeight() - 2 * SHADOW_SIZE;
        if (getModel().isPressed() && getModel().isArmed()) {
            g.setColor(PRESSED_SHADE);
            g.fillRoundRect(SHADOW_SIZE, SHADOW_SIZE, width, height, height, height);
        } else if (isEnabled() && getModel().isRollover()) {
            g.setColor(HOVER_LIGHT);
            g.fillRoundRect(SHADOW_SIZE, SHADOW_SIZE, width, height, height, height);
        }

        // An inner line shows which button has the keyboard focus
        if (isFocusOwner()) {
            g.setColor(textColor);
            g.drawRoundRect(SHADOW_SIZE + 4, SHADOW_SIZE + 4, width - 9, height - 9, height - 9, height - 9);
        }

        FontMetrics metrics = g.getFontMetrics(getFont());
        int textX = (getWidth() - metrics.stringWidth(getText())) / 2;
        int textY = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
        g.setFont(getFont());
        g.setColor(textColor);
        g.drawString(getText(), textX, textY);
        g.dispose();
    }
}
