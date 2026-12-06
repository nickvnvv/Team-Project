package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.NavigationController;

/**
 * The dark header along the top of the window: the app name on the left and one
 * pill-shaped tab per main view on the right. The tab of the view being shown is
 * highlighted; register the bar with the view manager model so it hears about view changes.
 */
public class NavigationBar extends JPanel implements PropertyChangeListener {

    private static final int VERTICAL_PADDING = 14;
    private static final int TAB_GAP = 6;
    private static final int TAB_PADDING = 16;
    private static final int TAB_HEIGHT = 36;
    private static final String PILL_STYLE = "arc: 999; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0";

    private final transient NavigationController navigationController;
    private final JPanel tabs = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    private final List<JButton> tabButtons = new ArrayList<>();
    private final List<String> tabViewNames = new ArrayList<>();

    /**
     * Creates a navigation bar with no tabs.
     *
     * @param navigationController the controller used to switch views
     */
    public NavigationBar(NavigationController navigationController) {
        super(new BorderLayout());
        this.navigationController = navigationController;
        setBackground(Theme.HEADER);
        setBorder(BorderFactory.createEmptyBorder(VERTICAL_PADDING, Theme.PADDING, VERTICAL_PADDING, Theme.PADDING));

        final JLabel appName = new JLabel("Recipe Organizer");
        appName.setFont(Theme.BRAND_FONT);
        appName.setForeground(Theme.HEADER_TEXT);
        tabs.setOpaque(false);
        add(appName, BorderLayout.WEST);
        add(tabs, BorderLayout.EAST);
    }

    /**
     * Adds a tab that shows the given view.
     *
     * @param label the tab text
     * @param viewName the name of the view the tab shows
     */
    public void addDestination(String label, String viewName) {
        final JButton button = new JButton(label);
        button.setFont(Theme.BODY_BOLD_FONT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + TAB_PADDING, TAB_HEIGHT));
        button.addActionListener(event -> navigationController.switchTo(viewName));
        if (!tabButtons.isEmpty()) {
            tabs.add(Box.createHorizontalStrut(TAB_GAP));
        }
        tabs.add(button);
        tabButtons.add(button);
        tabViewNames.add(viewName);
        highlight(button, false);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        for (int index = 0; index < tabButtons.size(); index++) {
            highlight(tabButtons.get(index), tabViewNames.get(index).equals(evt.getNewValue()));
        }
    }

    private static void highlight(JButton button, boolean current) {
        if (current) {
            button.putClientProperty(Widgets.STYLE, PILL_STYLE
                    + "; background: " + Theme.hex(Theme.ACCENT)
                    + "; hoverBackground: " + Theme.hex(Theme.ACCENT_HOVER)
                    + "; pressedBackground: " + Theme.hex(Theme.ACCENT_PRESSED)
                    + "; focusedBackground: " + Theme.hex(Theme.ACCENT)
                    + "; foreground: " + Theme.hex(Theme.HEADER_TEXT));
            button.setBackground(Theme.ACCENT);
        }
        else {
            button.putClientProperty(Widgets.STYLE, PILL_STYLE
                    + "; background: " + Theme.hex(Theme.HEADER)
                    + "; hoverBackground: " + Theme.hex(Theme.HEADER_HOVER)
                    + "; pressedBackground: " + Theme.hex(Theme.HEADER_HOVER)
                    + "; focusedBackground: " + Theme.hex(Theme.HEADER)
                    + "; foreground: " + Theme.hex(Theme.HEADER_TEXT));
            button.setBackground(Theme.HEADER);
        }
        button.setForeground(Theme.HEADER_TEXT);
    }
}
