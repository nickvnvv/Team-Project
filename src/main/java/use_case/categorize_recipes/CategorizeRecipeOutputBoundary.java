package use_case.categorize_recipes;

/** Output Boundary for Categorize Recipes. */
public interface CategorizeRecipeOutputBoundary {

    /**
     * Presents the current list after a category change or filter request.
     *
     * @param outputData the matching recipes and feedback
     */
    void prepareSuccessView(CategorizeRecipeOutputData outputData);

    /**
     * Presents a category update failure.
     *
     * @param errorMessage the message to show the user
     */
    void prepareFailView(String errorMessage);
}
