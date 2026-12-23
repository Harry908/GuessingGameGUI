import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

// Draws a piece of glass as the background of one component.
// The glass shows the blurred wallpaper behind it, bends that picture near the edge
// like a real lens, adds a color tint, and has a bright line of light around the rim.
public class GlassPainter {

    // How wide the bent edge is, and how far the picture is moved there, in pixels
    private static final double EDGE_WIDTH = 22;
    private static final double BEND_DISTANCE = 45;

    // Width of the bright line around the glass, in pixels
    private static final double RIM_WIDTH = 2;

    private final WallpaperPanel wallpaper;
    private final int cornerRadius;
    private final int shadowSize;

    // The finished glass is kept, and only created again when something changed
    private BufferedImage glassImage;
    private BufferedImage usedBackground;
    private Point usedPosition;
    private Color usedTint;

    // shadowSize is the space kept free around the glass for its soft shadow
    public GlassPainter(WallpaperPanel wallpaper, int cornerRadius, int shadowSize) {
        this.wallpaper = wallpaper;
        this.cornerRadius = cornerRadius;
        this.shadowSize = shadowSize;
    }

    // The alpha value of the tint decides how strong the tint is
    public void paint(Graphics graphics, JComponent component, Color tint) {
        int width = component.getWidth() - 2 * shadowSize;
        int height = component.getHeight() - 2 * shadowSize;
        if (width <= 0 || height <= 0) {
            return;
        }

        BufferedImage background = wallpaper.getBlurredImage();
        Point position = SwingUtilities.convertPoint(component, shadowSize, shadowSize, wallpaper);
        boolean sameSize = glassImage != null && glassImage.getWidth() == width && glassImage.getHeight() == height;
        if (!sameSize || background != usedBackground || !position.equals(usedPosition) || !tint.equals(usedTint)) {
            glassImage = createGlass(background, position, width, height, tint);
            usedBackground = background;
            usedPosition = position;
            usedTint = tint;
        }

        paintShadow(graphics, width, height);
        graphics.drawImage(glassImage, shadowSize, shadowSize, null);
    }

    // Many faint shapes on top of each other, from large to small, look like a soft shadow
    private void paintShadow(Graphics graphics, int width, int height) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(20, 10, 60, 4));
        for (int i = shadowSize; i > 0; i--) {
            int corner = 2 * (radiusFor(width, height) + i);
            g.fillRoundRect(shadowSize - i, shadowSize - i, width + 2 * i, height + 2 * i, corner, corner);
        }
        g.dispose();
    }

    // The corner radius can never be larger than half of the glass
    private int radiusFor(int width, int height) {
        return Math.min(cornerRadius, Math.min(width, height) / 2);
    }

    private BufferedImage createGlass(BufferedImage background, Point position, int width, int height, Color tint) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        double radius = radiusFor(width, height);
        double edgeWidth = Math.min(EDGE_WIDTH, radius);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Position measured from the center of the glass
                double fromCenterX = x + 0.5 - width / 2.0;
                double fromCenterY = y + 0.5 - height / 2.0;

                // Position measured from the center of the nearest rounded corner
                double cornerX = Math.abs(fromCenterX) - (width / 2.0 - radius);
                double cornerY = Math.abs(fromCenterY) - (height / 2.0 - radius);

                // depth: distance to the nearest edge (negative means outside the glass)
                // outX, outY: direction that points from here to that edge
                double depth;
                double outX = 0;
                double outY = 0;
                if (cornerX > 0 && cornerY > 0) {
                    double distance = Math.sqrt(cornerX * cornerX + cornerY * cornerY);
                    depth = radius - distance;
                    outX = Math.signum(fromCenterX) * cornerX / distance;
                    outY = Math.signum(fromCenterY) * cornerY / distance;
                } else if (cornerX > cornerY) {
                    depth = radius - cornerX;
                    outX = Math.signum(fromCenterX);
                } else {
                    depth = radius - cornerY;
                    outY = Math.signum(fromCenterY);
                }

                // Pixels on the border are partly transparent, which makes the edge smooth
                double alpha = limit(depth + 0.5, 0, 1);
                if (alpha == 0) {
                    continue;
                }

                // Near the edge, take the color from further inside: this is the lens effect
                double bend = 0;
                if (depth < edgeWidth) {
                    double closeness = 1 - Math.max(0, depth) / edgeWidth;
                    bend = closeness * closeness * BEND_DISTANCE;
                }
                int sourceX = (int) limit(position.x + x - outX * bend, 0, background.getWidth() - 1);
                int sourceY = (int) limit(position.y + y - outY * bend, 0, background.getHeight() - 1);
                Color color = new Color(background.getRGB(sourceX, sourceY));
                color = mix(color, tint, tint.getAlpha() / 255.0);

                // Light comes from the top left, so that corner and the opposite one shine most
                if (depth < RIM_WIDTH) {
                    double shine = 0.35 + 0.6 * Math.abs(outX + outY) / Math.sqrt(2);
                    color = mix(color, Color.WHITE, shine * (1 - Math.max(0, depth) / RIM_WIDTH));
                }

                int alphaBits = (int) (alpha * 255) << 24;
                image.setRGB(x, y, alphaBits | (color.getRGB() & 0xFFFFFF));
            }
        }
        return image;
    }

    // amount 0 gives the first color, amount 1 gives the second color
    private Color mix(Color first, Color second, double amount) {
        int red = (int) (first.getRed() + (second.getRed() - first.getRed()) * amount);
        int green = (int) (first.getGreen() + (second.getGreen() - first.getGreen()) * amount);
        int blue = (int) (first.getBlue() + (second.getBlue() - first.getBlue()) * amount);
        return new Color(red, green, blue);
    }

    private double limit(double value, double smallest, double largest) {
        return Math.max(smallest, Math.min(largest, value));
    }
}
