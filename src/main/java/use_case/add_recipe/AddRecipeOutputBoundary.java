package use_case.add_recipe;

/**
 * Output Boundary for adding a recipe.
 */
public interface AddRecipeOutputBoundary {

    /**
     * Prepares the view after the recipe was saved.
     *
     * @param outputData the saved recipe
     */
    void prepareSuccessView(AddRecipeOutputData outputData);

    /**
     * Prepares the view when the recipe could not be saved.
     *
     * @param errorMessage the message to show the user
     */
    void prepareFailView(String errorMessage);
}
