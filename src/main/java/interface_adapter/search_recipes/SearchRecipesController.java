package interface_adapter.search_recipes;

import use_case.search_recipes.SearchRecipesInputBoundary;
import use_case.search_recipes.SearchRecipesInputData;

/**
 * The Controller for the Search Recipes use case.
 */
public class SearchRecipesController {

    private final SearchRecipesInputBoundary searchRecipesInteractor;

    /**
     * Creates the controller.
     *
     * @param searchRecipesInteractor the use case to run
     */
    public SearchRecipesController(SearchRecipesInputBoundary searchRecipesInteractor) {
        this.searchRecipesInteractor = searchRecipesInteractor;
    }

    /**
     * Runs the Search Recipes use case.
     *
     * @param query the recipe name or ingredient the user typed
     */
    public void execute(String query) {
        searchRecipesInteractor.execute(new SearchRecipesInputData(query));
    }
}
