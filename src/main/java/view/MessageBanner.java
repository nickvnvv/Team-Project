package view;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A rounded, coloured banner for success, error and progress messages. It hides itself
 * when the message is blank.
 */
class MessageBanner extends JPanel {

    private static final int VERTICAL_PADDING = 8;
    private static final int HORIZONTAL_PADDING = 14;

    private final JLabel label = new JLabel();
    private final RoundedPanel card = new RoundedPanel(new BorderLayout(), Theme.CARD, null);

    /**
     * Creates a hidden banner.
     */
    MessageBanner() {
        super(new BorderLayout());
        setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);
        setBorder(BorderFactory.createEmptyBorder(Theme.GAP, 0, 0, 0));
        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setFont(Theme.BODY_BOLD_FONT);
        card.setBorder(BorderFactory.createEmptyBorder(
                VERTICAL_PADDING, HORIZONTAL_PADDING, VERTICAL_PADDING, HORIZONTAL_PADDING));
        card.add(label, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
        setVisible(false);
    }

    /**
     * Shows a success message in green.
     *
     * @param message the message, or a blank string to hide the banner
     */
    void showSuccess(String message) {
        display(message, Theme.SUCCESS, Theme.SUCCESS_BACKGROUND);
    }

    /**
     * Shows an error message in red.
     *
     * @param message the message, or a blank string to hide the banner
     */
    void showError(String message) {
        display(message, Theme.ERROR, Theme.ERROR_BACKGROUND);
    }

    /**
     * Shows a neutral progress message.
     *
     * @param message the message, or a blank string to hide the banner
     */
    void showInfo(String message) {
        display(message, Theme.TEXT_SECONDARY, Theme.CARD);
    }

    private void display(String message, Color text, Color background) {
        label.setText(message);
        label.setForeground(text);
        card.setColors(background, null);
        setVisible(!message.isBlank());
    }
}
