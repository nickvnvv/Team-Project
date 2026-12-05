package use_case.discover_recipes;

/**
 * Output Boundary for saving a discovered recipe.
 */
public interface SaveDiscoveredRecipeOutputBoundary {

    /**
     * Prepares the view after the recipe was saved.
     *
     * @param outputData the saved recipe
     */
    void prepareSuccessView(SaveDiscoveredRecipeOutputData outputData);

    /**
     * Prepares the view when the recipe could not be saved.
     *
     * @param errorMessage the message to show the user
     */
    void prepareFailView(String errorMessage);
}
