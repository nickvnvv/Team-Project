package use_case.discover_recipes;

/**
 * Output Boundary for the Discover Recipes use case.
 */
public interface DiscoverRecipesOutputBoundary {

    /**
     * Prepares the view for a lookup that found recipes.
     *
     * @param outputData the recipes found
     */
    void prepareSuccessView(DiscoverRecipesOutputData outputData);

    /**
     * Prepares the view for a lookup that failed or found nothing.
     *
     * @param errorMessage the message to show the user
     */
    void prepareFailView(String errorMessage);
}
