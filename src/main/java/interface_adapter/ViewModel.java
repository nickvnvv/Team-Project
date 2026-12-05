package interface_adapter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * The state of one view, which notifies its listeners (the view) when it changes
 * (Observer pattern).
 *
 * @param <T> the type of state this view model holds
 */
public class ViewModel<T> {

    /** The property name fired by {@link #firePropertyChange()}. */
    public static final String STATE_PROPERTY = "state";

    private final String viewName;
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private T state;

    /**
     * Creates a view model.
     *
     * @param viewName the name of the view, used as its CardLayout key
     */
    public ViewModel(String viewName) {
        this.viewName = viewName;
    }

    public String getViewName() {
        return viewName;
    }

    public T getState() {
        return state;
    }

    public void setState(T state) {
        this.state = state;
    }

    /**
     * Tells every listener that the state has changed.
     */
    public void firePropertyChange() {
        firePropertyChange(STATE_PROPERTY);
    }

    /**
     * Tells every listener that the given property of the state has changed.
     *
     * @param propertyName the name of the property that changed
     */
    public void firePropertyChange(String propertyName) {
        support.firePropertyChange(propertyName, null, state);
    }

    /**
     * Registers a listener for changes to this view model.
     *
     * @param listener the listener to notify
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
