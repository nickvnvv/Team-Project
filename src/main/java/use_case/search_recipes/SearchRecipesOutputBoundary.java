package use_case.search_recipes;

/**
 * Output Boundary for the Search Recipes use case.
 */
public interface SearchRecipesOutputBoundary {

    /**
     * Prepares the view for a search that found recipes.
     *
     * @param outputData the matching recipes
     */
    void prepareSuccessView(SearchRecipesOutputData outputData);

    /**
     * Prepares the view for a search that failed or found nothing.
     *
     * @param errorMessage the message to show the user
     */
    void prepareFailView(String errorMessage);
}
