import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JLabel;
import javax.swing.Timer;

// Shows a very large number with a headline and a line of detail below it.
// A new number pops in. The words below it either pop in too, or shake from side to side.
// Without a number (on the setup screen) only the words are shown.
public class AnnouncementLabel extends JLabel {

    private static final Font NUMBER_FONT = new Font("Segoe UI Black", Font.PLAIN, 104);
    private static final Font HEADLINE_FONT = new Font("Segoe UI Black", Font.PLAIN, 28);
    private static final Font DETAIL_FONT = new Font("Segoe UI", Font.BOLD, 17);

    // Vertical positions, measured from the top of the label
    private static final int NUMBER_AREA_HEIGHT = 104;
    private static final int NUMBER_BASELINE = 90;
    private static final int NUMBER_TOP = 14;

    // Vertical positions, measured from the top of the words
    private static final int HEADLINE_BASELINE = 28;
    private static final int DETAIL_BASELINE = 54;
    private static final int WORDS_HEIGHT = 64;

    private static final int FRAME_MILLISECONDS = 15;
    private static final double ANIMATION_MILLISECONDS = 450;
    private static final int SHAKE_DISTANCE = 12;

    private final boolean showsNumber;

    private String number = "";
    private Color numberTopColor = Color.WHITE;
    private Color numberBottomColor = Color.WHITE;
    private boolean numberIsNew;

    private String headline = "";
    private String detail = "";
    private Color topColor = Color.WHITE;
    private Color bottomColor = Color.WHITE;
    private boolean shaking;

    // How much of the animation is done: 0 is the start, 1 is the end
    private double progress = 1;
    private long startTime;
    private final Timer timer;

    public AnnouncementLabel(boolean showsNumber) {
        this.showsNumber = showsNumber;
        timer = new Timer(FRAME_MILLISECONDS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showNextFrame();
            }
        });
    }

    // Show a new number. The words pop in, or shake when shakeWords is true.
    public void showNumber(String number, String headline, String detail, Color topColor, Color bottomColor,
            boolean shakeWords) {
        this.number = number;
        numberTopColor = topColor;
        numberBottomColor = bottomColor;
        numberIsNew = true;
        showWords(headline, detail, topColor, bottomColor, shakeWords);
    }

    // The player made a typing mistake: the number stays as it is and only the words shake
    public void showMistake(String headline, String detail, Color topColor, Color bottomColor) {
        numberIsNew = false;
        showWords(headline, detail, topColor, bottomColor, true);
    }

    public void clear() {
        timer.stop();
        number = "";
        headline = "";
        detail = "";
        setText("");
        repaint();
    }

    private void showWords(String headline, String detail, Color topColor, Color bottomColor, boolean shaking) {
        this.headline = headline;
        this.detail = detail;
        this.topColor = topColor;
        this.bottomColor = bottomColor;
        this.shaking = shaking;

        // The label text is not drawn, but screen readers use it
        setText((number + " " + headline + " " + detail).trim());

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
        return new Dimension(100, wordsTop() + WORDS_HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    // The words are below the number, or at the top if there is no number
    private int wordsTop() {
        return showsNumber ? NUMBER_AREA_HEIGHT : 0;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        paintNumber(graphics);
        paintWords(graphics);
    }

    private void paintNumber(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        if (numberIsNew) {
            popIn(g, NUMBER_AREA_HEIGHT / 2.0);
        }
        g.setPaint(new GradientPaint(0, NUMBER_TOP, numberTopColor, 0, NUMBER_BASELINE, numberBottomColor));
        GradientLabel.drawCenteredText(g, number, NUMBER_FONT, getWidth(), NUMBER_BASELINE);
        g.dispose();
    }

    private void paintWords(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(0, wordsTop());
        if (shaking) {
            // Three swings that get smaller until the text stands still
            double swing = Math.sin(progress * 3 * 2 * Math.PI) * (1 - progress);
            g.translate(swing * SHAKE_DISTANCE, 0);
        } else {
            popIn(g, WORDS_HEIGHT / 2.0);
        }
        g.setPaint(new GradientPaint(0, HEADLINE_BASELINE - 22, topColor, 0, HEADLINE_BASELINE, bottomColor));
        GradientLabel.drawCenteredText(g, headline, HEADLINE_FONT, getWidth(), HEADLINE_BASELINE);
        g.setPaint(topColor);
        GradientLabel.drawCenteredText(g, detail, DETAIL_FONT, getWidth(), DETAIL_BASELINE);
        g.dispose();
    }

    // Make everything drawn afterward grow from its center while becoming visible
    private void popIn(Graphics2D g, double centerY) {
        double scale = popScale();
        g.translate(getWidth() / 2.0, centerY);
        g.scale(scale, scale);
        g.translate(-getWidth() / 2.0, -centerY);
        float visible = (float) Math.min(1, progress * 3);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, visible));
    }

    // Goes from 0.4 to 1, and becomes slightly larger than 1 on the way, which looks like a bounce.
    // This is the common "ease out back" animation formula.
    private double popScale() {
        double remaining = progress - 1;
        double bounce = 1 + 2.7 * Math.pow(remaining, 3) + 1.7 * Math.pow(remaining, 2);
        return 0.4 + 0.6 * bounce;
    }
}
