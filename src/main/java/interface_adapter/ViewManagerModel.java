package interface_adapter;

/**
 * Model for the View Manager. Its state is the name of the view currently shown.
 * An initial state of "" is used.
 */
public class ViewManagerModel extends ViewModel<String> {

    /**
     * Creates a view manager model with no view selected.
     */
    public ViewManagerModel() {
        super("view manager");
        setState("");
    }
}
