package view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

import javax.swing.Icon;

/**
 * A heart, filled (a favourite) or outlined (not a favourite), drawn as a shape so it stays
 * sharp at any size and needs no image file.
 */
public final class HeartIcon implements Icon {

    // The heart in a 1 x 1 box.
    private static final Path2D UNIT_HEART = new Path2D.Double();

    static {
        UNIT_HEART.moveTo(0.5, 0.92);
        UNIT_HEART.curveTo(0.5, 0.92, 0.04, 0.63, 0.04, 0.34);
        UNIT_HEART.curveTo(0.04, 0.17, 0.17, 0.06, 0.31, 0.06);
        UNIT_HEART.curveTo(0.40, 0.06, 0.47, 0.11, 0.5, 0.19);
        UNIT_HEART.curveTo(0.53, 0.11, 0.60, 0.06, 0.69, 0.06);
        UNIT_HEART.curveTo(0.83, 0.06, 0.96, 0.17, 0.96, 0.34);
        UNIT_HEART.curveTo(0.96, 0.63, 0.5, 0.92, 0.5, 0.92);
        UNIT_HEART.closePath();
    }

    private final int size;
    private final boolean filled;
    private final Color color;

    /**
     * Creates the icon.
     * @param size the width and height in pixels
     * @param filled true for a solid heart, false for an outline
     * @param color the heart's colour
     */
    public HeartIcon(int size, boolean filled, Color color) {
        this.size = size;
        this.filled = filled;
        this.color = color;
    }

    @Override
    public void paintIcon(Component component, Graphics g, int x, int y) {
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        final float stroke = Math.max(1.5f, size / 11f);
        // Leave room for half the outline on every side.
        final double inset = filled ? 0 : stroke / 2.0;
        final AffineTransform toSize = new AffineTransform();
        toSize.translate(x + inset, y + inset);
        toSize.scale(size - 2 * inset, size - 2 * inset);
        final java.awt.Shape heart = toSize.createTransformedShape(UNIT_HEART);
        g2.setColor(color);
        if (filled) {
            g2.fill(heart);
        }
        else {
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(heart);
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
