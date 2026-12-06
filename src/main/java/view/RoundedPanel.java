package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

import javax.swing.JPanel;

/**
 * A panel painted as a rounded card with a fill colour and an optional border colour.
 */
class RoundedPanel extends JPanel {

    private Color fill;
    private Color outline;

    /**
     * Creates a rounded panel.
     *
     * @param layout the layout of the panel's children
     * @param fill the card's background colour
     * @param outline the card's border colour, or null for no border
     */
    RoundedPanel(LayoutManager layout, Color fill, Color outline) {
        super(layout);
        this.fill = fill;
        this.outline = outline;
        setOpaque(false);
    }

    /**
     * Changes the card's colours.
     *
     * @param newFill the background colour
     * @param newOutline the border colour, or null for no border
     */
    void setColors(Color newFill, Color newOutline) {
        fill = newFill;
        outline = newOutline;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        final Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.ARC, Theme.ARC);
        if (outline != null) {
            g2.setColor(outline);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.ARC, Theme.ARC);
        }
        g2.dispose();
        super.paintComponent(graphics);
    }
}
