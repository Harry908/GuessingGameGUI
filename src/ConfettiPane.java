import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JComponent;
import javax.swing.Timer;

// A see-through layer over the whole window that drops confetti after a win
public class ConfettiPane extends JComponent {

    private static final int NUMBER_OF_PIECES = 150;
    private static final int FRAME_MILLISECONDS = 16;
    private static final Color[] COLORS = {
        new Color(255, 95, 110), new Color(255, 200, 70), new Color(90, 225, 140),
        new Color(80, 190, 255), new Color(200, 130, 255), new Color(255, 140, 210)
    };

    // One piece of paper
    private static class Piece {
        private double x;
        private double y;
        private double sidewaysSpeed;
        private double fallSpeed;
        private double angle;
        private double turnSpeed;
        private Color color;
    }

    private final Random random = new Random();
    private final List<Piece> pieces = new ArrayList<Piece>();
    private final Timer timer;

    public ConfettiPane() {
        timer = new Timer(FRAME_MILLISECONDS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                movePieces();
            }
        });
    }

    public void start() {
        pieces.clear();
        for (int i = 0; i < NUMBER_OF_PIECES; i++) {
            Piece piece = new Piece();
            piece.x = random.nextDouble() * getParent().getWidth();
            // Start at different heights above the window, so the pieces do not arrive together
            piece.y = -20 - random.nextDouble() * getParent().getHeight() * 0.8;
            piece.sidewaysSpeed = random.nextDouble() * 2 - 1;
            piece.fallSpeed = 4 + random.nextDouble() * 4;
            piece.angle = random.nextDouble() * Math.PI;
            piece.turnSpeed = random.nextDouble() * 0.3 - 0.15;
            piece.color = COLORS[random.nextInt(COLORS.length)];
            pieces.add(piece);
        }
        setVisible(true);
        timer.restart();
    }

    public void stop() {
        timer.stop();
        pieces.clear();
        setVisible(false);
    }

    private void movePieces() {
        boolean allFallen = true;
        for (Piece piece : pieces) {
            piece.x += piece.sidewaysSpeed;
            piece.y += piece.fallSpeed;
            piece.angle += piece.turnSpeed;
            if (piece.y < getHeight() + 20) {
                allFallen = false;
            }
        }
        if (allFallen) {
            stop();
        } else {
            repaint();
        }
    }

    // Let mouse clicks go through to the buttons below
    @Override
    public boolean contains(int x, int y) {
        return false;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        for (Piece piece : pieces) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.translate(piece.x, piece.y);
            g.rotate(piece.angle);
            g.setColor(piece.color);
            g.fillRect(-5, -3, 10, 6);
            g.dispose();
        }
    }
}
