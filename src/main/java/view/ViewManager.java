package view;

import java.awt.CardLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JPanel;

import interface_adapter.ViewManagerModel;

/**
 * The View Manager for the program. It listens for property change events in the
 * ViewManagerModel and updates which view is visible.
 */
public class ViewManager implements PropertyChangeListener {

    private final CardLayout cardLayout;
    private final JPanel views;

    /**
     * Creates a view manager and registers it with the view manager model.
     *
     * @param views the panel holding every view, laid out with the card layout
     * @param cardLayout the card layout of the views panel
     * @param viewManagerModel the model whose state is the current view name
     */
    public ViewManager(JPanel views, CardLayout cardLayout, ViewManagerModel viewManagerModel) {
        this.views = views;
        this.cardLayout = cardLayout;
        viewManagerModel.addPropertyChangeListener(this);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        cardLayout.show(views, (String) evt.getNewValue());
    }
}
