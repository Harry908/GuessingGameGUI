import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JLabel;
import javax.swing.Timer;

// Shows a large colored headline with a smaller line of detail below it.
// A new announcement either pops in or shakes from side to side.
public class AnnouncementLabel extends JLabel {

    private static final Font HEADLINE_FONT = new Font("Segoe UI Black", Font.PLAIN, 32);
    private static final Font DETAIL_FONT = new Font("Segoe UI", Font.BOLD, 17);

    private static final int HEADLINE_BASELINE = 42;
    private static final int DETAIL_BASELINE = 74;
    private static final int HEIGHT = 92;

    private static final int FRAME_MILLISECONDS = 15;
    private static final double ANIMATION_MILLISECONDS = 450;
    private static final int SHAKE_DISTANCE = 12;

    private String headline = "";
    private String detail = "";
    private Color topColor = Color.WHITE;
    private Color bottomColor = Color.WHITE;
    private boolean shaking;

    // How much of the animation is done: 0 is the start, 1 is the end
    private double progress = 1;
    private long startTime;
    private final Timer timer;

    public AnnouncementLabel() {
        timer = new Timer(FRAME_MILLISECONDS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showNextFrame();
            }
        });
    }

    // Good or neutral news: the text grows quickly into place
    public void popIn(String headline, String detail, Color topColor, Color bottomColor) {
        announce(headline, detail, topColor, bottomColor, false);
    }

    // Bad news or a mistake: the text shakes
    public void shake(String headline, String detail, Color topColor, Color bottomColor) {
        announce(headline, detail, topColor, bottomColor, true);
    }

    public void clear() {
        timer.stop();
        headline = "";
        detail = "";
        setText("");
        repaint();
    }

    private void announce(String headline, String detail, Color topColor, Color bottomColor, boolean shaking) {
        this.headline = headline;
        this.detail = detail;
        this.topColor = topColor;
        this.bottomColor = bottomColor;
        this.shaking = shaking;

        // The label text is not drawn, but screen readers use it
        setText(headline + " " + detail);

        progress = 0;
        startTime = System.nanoTime();
        timer.restart();
        repaint();
    }

    private void showNextFrame() {
        double elapsedMilliseconds = (System.nanoTime() - startTime) / 1000000.0;
        progress = Math.min(1, elapsedMilliseconds / ANIMATION_MILLISECONDS);
        if (progress == 1) {
            timer.stop();
        }
        repaint();
    }

    // Always the same height, so the other parts do not move when the text changes
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(100, HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (shaking) {
            // Three swings that get smaller until the text stands still
            double swing = Math.sin(progress * 3 * 2 * Math.PI) * (1 - progress);
            g.translate(swing * SHAKE_DISTANCE, 0);
        } else {
            // Grow from the center of the label while becoming visible
            double scale = popScale();
            g.translate(getWidth() / 2.0, getHeight() / 2.0);
            g.scale(scale, scale);
            g.translate(-getWidth() / 2.0, -getHeight() / 2.0);
            float visible = (float) Math.min(1, progress * 3);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, visible));
        }

        g.setPaint(new GradientPaint(0, HEADLINE_BASELINE - 26, topColor, 0, HEADLINE_BASELINE, bottomColor));
        GradientLabel.drawCenteredText(g, headline, HEADLINE_FONT, getWidth(), HEADLINE_BASELINE);
        g.setPaint(topColor);
        GradientLabel.drawCenteredText(g, detail, DETAIL_FONT, getWidth(), DETAIL_BASELINE);
        g.dispose();
    }

    // Goes from 0.4 to 1, and becomes slightly larger than 1 on the way, which looks like a bounce.
    // This is the common "ease out back" animation formula.
    private double popScale() {
        double remaining = progress - 1;
        double bounce = 1 + 2.7 * Math.pow(remaining, 3) + 1.7 * Math.pow(remaining, 2);
        return 0.4 + 0.6 * bounce;
    }
}
