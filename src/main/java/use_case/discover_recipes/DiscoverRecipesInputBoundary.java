package use_case.discover_recipes;

/**
 * Input Boundary for the Discover Recipes use case.
 */
public interface DiscoverRecipesInputBoundary {

    /**
     * Looks up recipes in the external recipe database.
     *
     * @param inputData the keyword to search for
     */
    void execute(DiscoverRecipesInputData inputData);
}
