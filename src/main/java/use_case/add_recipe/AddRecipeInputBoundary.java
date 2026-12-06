package use_case.add_recipe;

/**
 * Input Boundary for adding a recipe the user typed in.
 */
public interface AddRecipeInputBoundary {

    /**
     * Validates the recipe and, if it is valid, saves it into the user's collection.
     *
     * @param inputData the recipe the user entered
     */
    void execute(AddRecipeInputData inputData);
}
