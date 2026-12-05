package interface_adapter.search_recipes;

import interface_adapter.ViewModel;

/**
 * The View Model for the Search Recipes view.
 */
public class SearchRecipesViewModel extends ViewModel<SearchRecipesState> {

    /** The name of the Search Recipes view. */
    public static final String VIEW_NAME = "search recipes";

    /**
     * Creates the view model with an empty state.
     */
    public SearchRecipesViewModel() {
        super(VIEW_NAME);
        setState(new SearchRecipesState());
    }
}
