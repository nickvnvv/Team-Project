package interface_adapter.discover_recipes;

import interface_adapter.ViewModel;

/**
 * The View Model for the Discover Recipes view.
 */
public class DiscoverRecipesViewModel extends ViewModel<DiscoverRecipesState> {

    /** The name of the Discover Recipes view. */
    public static final String VIEW_NAME = "discover recipes";

    /**
     * Creates the view model with an empty state.
     */
    public DiscoverRecipesViewModel() {
        super(VIEW_NAME);
        setState(new DiscoverRecipesState());
    }
}
