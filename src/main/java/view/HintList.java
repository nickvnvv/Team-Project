package view;

import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JList;
import javax.swing.ListModel;
import javax.swing.ListSelectionModel;

/**
 * A single-selection list of recipe cards that shows a friendly, centred grey hint
 * instead of a blank box while it is empty.
 *
 * @param <T> the type of the list's items
 */
class HintList<T> extends JList<T> {

    private String hint = "";

    /**
     * Creates a list showing the given model.
     *
     * @param model the items
     */
    HintList(ListModel<T> model) {
        super(model);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setBackground(Theme.BACKGROUND);
        setOpaque(true);
    }

    /**
     * Sets the hint shown while the list is empty.
     *
     * @param newHint the hint, or a blank string for none
     */
    void setEmptyHint(String newHint) {
        hint = newHint;
        repaint();
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (getModel().getSize() == 0 && !hint.isBlank()) {
            final Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(Theme.BODY_FONT);
            g2.setColor(Theme.TEXT_SECONDARY);
            final FontMetrics metrics = g2.getFontMetrics();
            final Rectangle area = getVisibleRect();
            final List<String> lines = wrap(metrics, area.width - 2 * Theme.PADDING);
            int baseline = area.y + (area.height - lines.size() * metrics.getHeight()) / 2 + metrics.getAscent();
            for (String line : lines) {
                g2.drawString(line, area.x + (area.width - metrics.stringWidth(line)) / 2, baseline);
                baseline += metrics.getHeight();
            }
            g2.dispose();
        }
    }

    /**
     * Breaks the hint into lines no wider than the given width.
     *
     * @param metrics the metrics of the hint's font
     * @param width the widest a line may be
     * @return the lines
     */
    private List<String> wrap(FontMetrics metrics, int width) {
        final List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : hint.split(" ")) {
            final String longer = (line + " " + word).strip();
            if (metrics.stringWidth(longer) > width && !line.isEmpty()) {
                lines.add(line);
                line = word;
            }
            else {
                line = longer;
            }
        }
        lines.add(line);
        return lines;
    }
}
