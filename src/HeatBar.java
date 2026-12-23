import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JComponent;
import javax.swing.Timer;

// A progress bar that shows how close the last guess was.
// Empty and blue means far away (cold), full and red means very close (hot).
public class HeatBar extends JComponent {

    private static final int BAR_HEIGHT = 14;
    private static final int FRAME_MILLISECONDS = 15;

    private static final Color EMPTY_COLOR = new Color(255, 255, 255, 30);
    private static final Color OUTLINE_COLOR = new Color(255, 255, 255, 90);
    private static final float[] HEAT_POSITIONS = {0f, 0.5f, 1f};
    private static final Color[] HEAT_COLORS = {
        new Color(80, 150, 255), new Color(255, 200, 90), new Color(255, 70, 80)
    };

    // Both values go from 0 (empty) to 1 (full)
    private double shownHeat = 0;
    private double targetHeat = 0;
    private final Timer timer;

    public HeatBar() {
        timer = new Timer(FRAME_MILLISECONDS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                moveTowardTarget();
            }
        });
    }

    // Slide to the heat of a new guess.
    // differential is the distance to the answer, max is the largest distance possible.
    public void showDifferential(int differential, int max) {
        if (differential == 0) {
            targetHeat = 1;
        } else {
            targetHeat = 1 - (double) differential / max;
        }
        timer.restart();
    }

    public void clear() {
        timer.stop();
        shownHeat = 0;
        targetHeat = 0;
        repaint();
    }

    // Each frame covers a part of the remaining way, so the bar slows down at the end
    private void moveTowardTarget() {
        shownHeat += (targetHeat - shownHeat) * 0.12;
        if (Math.abs(targetHeat - shownHeat) < 0.002) {
            shownHeat = targetHeat;
            timer.stop();
        }
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(100, BAR_HEIGHT);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth() - 1;
        int top = (getHeight() - BAR_HEIGHT) / 2;
        int height = BAR_HEIGHT - 1;
        g.setColor(EMPTY_COLOR);
        g.fillRoundRect(0, top, width, height, height, height);

        int filledWidth = (int) (width * shownHeat);
        if (filledWidth > 0) {
            g.setPaint(new LinearGradientPaint(0, 0, width, 0, HEAT_POSITIONS, HEAT_COLORS));
            g.fillRoundRect(0, top, filledWidth, height, height, height);
        }

        g.setColor(OUTLINE_COLOR);
        g.drawRoundRect(0, top, width, height, height, height);
        g.dispose();
    }
}
