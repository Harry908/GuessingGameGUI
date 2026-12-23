import java.awt.Color;
import java.awt.Graphics;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

// A large sheet of glass that holds the parts of one screen
public class GlassPanel extends JPanel {

    private static final int CORNER_RADIUS = 36;
    private static final int SHADOW_SIZE = 14;
    private static final int PADDING = 24;

    // Mostly white, so that dark text on the glass is easy to read
    private static final Color TINT = new Color(255, 255, 255, 145);

    private final GlassPainter glassPainter;

    public GlassPanel(WallpaperPanel wallpaper, LayoutManager layout) {
        super(layout);
        glassPainter = new GlassPainter(wallpaper, CORNER_RADIUS, SHADOW_SIZE);
        setOpaque(false);
        int space = SHADOW_SIZE + PADDING;
        setBorder(BorderFactory.createEmptyBorder(space, space, space, space));
    }

    @Override
    protected void paintComponent(Graphics g) {
        glassPainter.paint(g, this, TINT);
    }
}
