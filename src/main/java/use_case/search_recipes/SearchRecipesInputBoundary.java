package use_case.search_recipes;

/**
 * Input Boundary for the Search Recipes use case.
 */
public interface SearchRecipesInputBoundary {

    /**
     * Searches the saved recipes.
     *
     * @param inputData the search query
     */
    void execute(SearchRecipesInputData inputData);
}
