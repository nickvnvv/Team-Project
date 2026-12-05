package use_case.discover_recipes;

/**
 * Input Boundary for saving a discovered recipe into the user's collection.
 */
public interface SaveDiscoveredRecipeInputBoundary {

    /**
     * Saves the discovered recipe.
     *
     * @param inputData which recipe to save
     */
    void execute(SaveDiscoveredRecipeInputData inputData);
}
