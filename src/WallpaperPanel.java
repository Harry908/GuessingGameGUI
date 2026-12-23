import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

// The colorful background behind the glass.
// It also keeps a blurred copy of itself, which GlassPainter uses to draw frosted glass.
public class WallpaperPanel extends JPanel {

    // The blurred copy is made by shrinking the picture this many times and enlarging it again
    private static final int BLUR_AMOUNT = 12;

    private BufferedImage sharpImage;
    private BufferedImage blurredImage;

    @Override
    protected void paintComponent(Graphics g) {
        createImagesIfNeeded();
        g.drawImage(sharpImage, 0, 0, null);
    }

    public BufferedImage getBlurredImage() {
        createImagesIfNeeded();
        return blurredImage;
    }

    // Create the pictures the first time, and again whenever the window size changes
    private void createImagesIfNeeded() {
        int width = Math.max(1, getWidth());
        int height = Math.max(1, getHeight());
        if (sharpImage != null && sharpImage.getWidth() == width && sharpImage.getHeight() == height) {
            return;
        }
        sharpImage = createWallpaper(width, height);
        BufferedImage smallImage = resize(sharpImage, width / BLUR_AMOUNT + 1, height / BLUR_AMOUNT + 1);
        blurredImage = resize(smallImage, width, height);
    }

    private BufferedImage createWallpaper(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setPaint(new GradientPaint(0, 0, new Color(70, 120, 255), width, height, new Color(255, 120, 170)));
        g.fillRect(0, 0, width, height);

        // Circle positions and sizes are percentages of the window size
        drawCircle(g, width, height, 5, 12, 75, new Color(60, 210, 240), new Color(50, 110, 250));
        drawCircle(g, width, height, 95, 30, 65, new Color(190, 110, 255), new Color(110, 70, 235));
        drawCircle(g, width, height, 5, 80, 70, new Color(255, 120, 190), new Color(150, 80, 240));
        drawCircle(g, width, height, 92, 92, 70, new Color(255, 200, 100), new Color(255, 100, 120));

        g.dispose();
        return image;
    }

    // Draw one circle whose color fades from top to bottom
    private void drawCircle(Graphics2D g, int width, int height, int centerXPercent, int centerYPercent,
            int sizePercent, Color topColor, Color bottomColor) {
        int size = width * sizePercent / 100;
        int x = width * centerXPercent / 100 - size / 2;
        int y = height * centerYPercent / 100 - size / 2;
        g.setPaint(new GradientPaint(0, y, topColor, 0, y + size, bottomColor));
        g.fillOval(x, y, size, size);
    }

    private BufferedImage resize(BufferedImage source, int width, int height) {
        BufferedImage result = source;
        // Shrink in steps of one half, so that every pixel counts and the blur is smooth
        while (result.getWidth() / 2 > width && result.getHeight() / 2 > height) {
            result = drawScaled(result, result.getWidth() / 2, result.getHeight() / 2);
        }
        // Enlarge in steps of two for the same reason
        while (result.getWidth() * 2 < width && result.getHeight() * 2 < height) {
            result = drawScaled(result, result.getWidth() * 2, result.getHeight() * 2);
        }
        return drawScaled(result, width, height);
    }

    private BufferedImage drawScaled(BufferedImage source, int width, int height) {
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(source, 0, 0, width, height, null);
        g.dispose();
        return result;
    }
}
