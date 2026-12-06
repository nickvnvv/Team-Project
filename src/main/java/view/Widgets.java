package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.text.JTextComponent;

/**
 * Creates components styled with the app's {@link Theme}, so every view looks the same.
 */
final class Widgets {

    /** The FlatLaf client property holding a component's style. */
    static final String STYLE = "FlatLaf.style";

    private static final String PLACEHOLDER = "JTextField.placeholderText";
    private static final int SUBTITLE_GAP = 4;
    private static final int BUTTON_PADDING = 18;
    private static final int BUTTON_HEIGHT = 36;

    private Widgets() {
    }

    /**
     * Creates the top of a screen: a big orange serif title, a one-line grey subtitle and
     * then the given rows, stacked vertically.
     *
     * @param title the screen title
     * @param subtitle a sentence explaining the screen
     * @param rows the rows to show below the subtitle
     * @return the header panel
     */
    static JPanel header(String title, String subtitle, JComponent... rows) {
        final JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, Theme.GAP, 0));

        final JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Theme.ACCENT);
        final JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.BODY_FONT);
        subtitleLabel.setForeground(Theme.TEXT_SECONDARY);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(SUBTITLE_GAP, 0, 0, 0));

        header.add(titleLabel);
        header.add(subtitleLabel);
        for (JComponent row : rows) {
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            header.add(row);
        }
        return header;
    }

    /**
     * Lays out components left to right with even gaps, as one row of a header or form.
     *
     * @param items the components, in order
     * @return the row
     */
    static JPanel row(JComponent... items) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(Theme.GAP + SUBTITLE_GAP, 0, 0, 0));
        for (int index = 0; index < items.length; index++) {
            if (index > 0) {
                row.add(Box.createHorizontalStrut(Theme.GAP));
            }
            row.add(items[index]);
        }
        return row;
    }

    /**
     * Creates a field label in the secondary text colour.
     *
     * @param text the label text
     * @return the label
     */
    static JLabel label(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(Theme.BODY_BOLD_FONT);
        label.setForeground(Theme.TEXT_SECONDARY);
        return label;
    }

    /**
     * Creates a main action button, filled orange with cream text.
     *
     * @param text the button text
     * @return the button
     */
    static JButton primaryButton(String text) {
        final JButton button = button(text, Theme.ACCENT, Theme.BACKGROUND);
        button.putClientProperty(STYLE, "borderWidth: 0; focusWidth: 0; innerFocusWidth: 0"
                + "; background: " + Theme.hex(Theme.ACCENT)
                + "; hoverBackground: " + Theme.hex(Theme.ACCENT_HOVER)
                + "; pressedBackground: " + Theme.hex(Theme.ACCENT_PRESSED)
                + "; focusedBackground: " + Theme.hex(Theme.ACCENT)
                + "; disabledBackground: " + Theme.hex(Theme.ACCENT_DISABLED)
                + "; foreground: " + Theme.hex(Theme.BACKGROUND)
                + "; disabledText: " + Theme.hex(Theme.BACKGROUND));
        return button;
    }

    /**
     * Creates a secondary button, outlined in orange.
     *
     * @param text the button text
     * @return the button
     */
    static JButton secondaryButton(String text) {
        final JButton button = button(text, Theme.BACKGROUND, Theme.ACCENT);
        button.putClientProperty(STYLE, "focusWidth: 0; innerFocusWidth: 0"
                + "; borderColor: " + Theme.hex(Theme.ACCENT)
                + "; hoverBorderColor: " + Theme.hex(Theme.ACCENT_HOVER)
                + "; focusedBorderColor: " + Theme.hex(Theme.ACCENT)
                + "; background: " + Theme.hex(Theme.BACKGROUND)
                + "; hoverBackground: " + Theme.hex(Theme.CARD)
                + "; pressedBackground: " + Theme.hex(Theme.CARD_BORDER)
                + "; focusedBackground: " + Theme.hex(Theme.BACKGROUND)
                + "; foreground: " + Theme.hex(Theme.ACCENT));
        return button;
    }

    /**
     * Creates a rounded text field with a grey placeholder hint.
     *
     * @param columns the field's width in characters
     * @param placeholder the hint shown while the field is empty
     * @return the field
     */
    static JTextField textField(int columns, String placeholder) {
        final JTextField field = new JTextField(columns);
        styleText(field, placeholder);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, BUTTON_HEIGHT));
        return field;
    }

    /**
     * Gives a text component the theme's font and colours and a placeholder hint.
     *
     * @param field the text component
     * @param placeholder the hint shown while it is empty
     */
    static void styleText(JTextComponent field, String placeholder) {
        field.setFont(Theme.BODY_FONT);
        field.setForeground(Theme.TEXT);
        field.setBackground(Theme.FIELD);
        field.putClientProperty(PLACEHOLDER, placeholder);
    }

    /**
     * Wraps a list in a borderless, vertically scrolling pane on the page background.
     *
     * @param list the list
     * @return the scroll pane
     */
    static JScrollPane listScroller(JComponent list) {
        final JScrollPane scroller = new JScrollPane(list);
        scroller.setBorder(BorderFactory.createEmptyBorder());
        scroller.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroller.getViewport().setBackground(Theme.BACKGROUND);
        scroller.getVerticalScrollBar().setUnitIncrement(Theme.PADDING);
        return scroller;
    }

    /**
     * Places two components side by side with a thin, subtle divider.
     *
     * @param left the left component
     * @param right the right component
     * @param dividerLocation the starting width of the left component
     * @return the split pane
     */
    static JSplitPane splitPane(JComponent left, JComponent right, int dividerLocation) {
        final JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setOpaque(false);
        splitPane.setBackground(Theme.BACKGROUND);
        splitPane.setDividerSize(Theme.DIVIDER_SIZE);
        splitPane.setDividerLocation(dividerLocation);
        splitPane.setContinuousLayout(true);
        return splitPane;
    }

    private static JButton button(String text, Color background, Color foreground) {
        final JButton button = new JButton(text);
        button.setFont(Theme.BODY_BOLD_FONT);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        final int width = button.getPreferredSize().width + BUTTON_PADDING;
        button.setPreferredSize(new Dimension(width, BUTTON_HEIGHT));
        return button;
    }
}
