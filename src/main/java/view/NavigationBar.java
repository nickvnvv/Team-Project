package view;

import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JPanel;

import interface_adapter.NavigationController;

/**
 * A row of buttons along the top of the window, one per main view.
 */
public class NavigationBar extends JPanel {

    private final transient NavigationController navigationController;

    /**
     * Creates an empty navigation bar.
     *
     * @param navigationController the controller used to switch views
     */
    public NavigationBar(NavigationController navigationController) {
        super(new FlowLayout(FlowLayout.LEFT));
        this.navigationController = navigationController;
    }

    /**
     * Adds a button that shows the given view.
     *
     * @param label the button text
     * @param viewName the name of the view the button shows
     */
    public void addDestination(String label, String viewName) {
        final JButton button = new JButton(label);
        button.addActionListener(event -> navigationController.switchTo(viewName));
        add(button);
    }
}
