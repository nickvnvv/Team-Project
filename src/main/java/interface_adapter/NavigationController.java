package interface_adapter;

/**
 * Controller for switching between the application's main views.
 */
public class NavigationController {

    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a navigation controller.
     *
     * @param viewManagerModel the model whose state is the current view
     */
    public NavigationController(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Shows the view with the given name.
     *
     * @param viewName the name of the view to show
     */
    public void switchTo(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.firePropertyChange();
    }
}
