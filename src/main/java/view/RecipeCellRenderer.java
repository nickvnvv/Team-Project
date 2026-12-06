package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.function.Function;
import java.util.function.IntFunction;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;

/**
 * Draws each recipe in a list as a rounded card: the recipe name in bold and a small grey
 * second line below it. The selected card is tinted orange.
 *
 * @param <T> the type of the list's items
 */
class RecipeCellRenderer<T> implements ListCellRenderer<T> {

    private static final int ROW_SPACING = 4;
    private static final int CARD_PADDING = 10;
    private static final int CARD_SIDE_PADDING = 14;
    private static final String HTML_DISABLE = "html.disable";

    private final JPanel cell = new JPanel(new BorderLayout());
    private final RoundedPanel card = new RoundedPanel(new BorderLayout(0, 2), Theme.CARD, Theme.CARD_BORDER);
    private final JLabel titleLabel = new JLabel();
    private final JLabel subtitleLabel = new JLabel();
    private final Function<T, String> titleOf;
    private final IntFunction<String> subtitleAt;

    /**
     * Creates a renderer.
     *
     * @param titleOf gives the name shown for an item
     * @param subtitleAt gives the second line shown for the item at an index
     */
    RecipeCellRenderer(Function<T, String> titleOf, IntFunction<String> subtitleAt) {
        this.titleOf = titleOf;
        this.subtitleAt = subtitleAt;
        titleLabel.setFont(Theme.BODY_BOLD_FONT);
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.putClientProperty(HTML_DISABLE, Boolean.TRUE);
        subtitleLabel.setFont(Theme.SMALL_FONT);
        subtitleLabel.setForeground(Theme.TEXT_SECONDARY);
        subtitleLabel.putClientProperty(HTML_DISABLE, Boolean.TRUE);

        card.setBorder(BorderFactory.createEmptyBorder(
                CARD_PADDING, CARD_SIDE_PADDING, CARD_PADDING, CARD_SIDE_PADDING));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(subtitleLabel, BorderLayout.SOUTH);
        cell.setOpaque(false);
        cell.setBorder(BorderFactory.createEmptyBorder(ROW_SPACING, ROW_SPACING, ROW_SPACING, ROW_SPACING + 2));
        cell.add(card, BorderLayout.CENTER);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends T> list, T value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        titleLabel.setText(titleOf.apply(value));
        subtitleLabel.setText(subtitleAt.apply(index) + " ");
        if (isSelected) {
            card.setColors(Theme.SELECTION, Theme.ACCENT);
        }
        else {
            card.setColors(Theme.CARD, Theme.CARD_BORDER);
        }
        return cell;
    }
}
