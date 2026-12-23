import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

// A scroll bar without arrows: only a thin, round, see-through handle
public class ThinScrollBarUI extends BasicScrollBarUI {

    private static final Color HANDLE_COLOR = new Color(255, 255, 255, 110);

    @Override
    protected void paintTrack(Graphics g, JComponent component, Rectangle track) {
        // Draw nothing, so the glass stays visible
    }

    @Override
    protected void paintThumb(Graphics graphics, JComponent component, Rectangle handle) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(HANDLE_COLOR);
        g.fillRoundRect(handle.x + 1, handle.y, handle.width - 2, handle.height, handle.width, handle.width);
        g.dispose();
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return createHiddenButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return createHiddenButton();
    }

    private JButton createHiddenButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        return button;
    }
}
