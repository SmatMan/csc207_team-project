package view.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JComponent;

import view.theme.Theme;

/**
 * A round heart button that sits on a recipe photo: an outline when the recipe isn't a
 * favourite, a filled terracotta heart when it is. Clicking it runs the given action; the
 * heart only changes once {@link #setFavourite(boolean)} is called with the new state.
 */
public final class FavouriteBadge extends JComponent {

    public static final int SIZE = 32;
    private static final int HEART_SIZE = 16;

    private final Runnable onClick;
    private boolean favourite;
    private boolean hovered;

    /**
     * Creates the badge.
     * @param favourite whether the recipe starts as a favourite
     * @param onClick what to do when clicked (usually: add or remove the favourite)
     */
    public FavouriteBadge(boolean favourite, Runnable onClick) {
        this.onClick = onClick;
        setPreferredSize(new Dimension(SIZE, SIZE));
        setSize(SIZE, SIZE);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFavourite(favourite);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                FavouriteBadge.this.onClick.run();
            }

            @Override
            public void mouseEntered(MouseEvent evt) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                hovered = false;
                repaint();
            }
        });
    }

    /**
     * Shows whether the recipe is a favourite.
     * @param isFavourite true for a filled heart
     */
    public void setFavourite(boolean isFavourite) {
        this.favourite = isFavourite;
        setToolTipText(isFavourite ? "Remove from favourites" : "Add to favourites");
        repaint();
    }

    public boolean isFavourite() {
        return favourite;
    }

    @Override
    protected void paintComponent(Graphics g) {
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(255, 255, 255, hovered ? 255 : 235));
        g2.fillOval(0, 0, SIZE, SIZE);
        g2.dispose();

        final Color heartColor = favourite || hovered ? Theme.PRIMARY : Theme.TEXT;
        final int offset = (SIZE - HEART_SIZE) / 2;
        new HeartIcon(HEART_SIZE, favourite, heartColor).paintIcon(this, g, offset, offset + 1);
    }
}
