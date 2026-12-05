package interface_adapter.discover_recipes;

import use_case.discover_recipes.DiscoverRecipesInputBoundary;
import use_case.discover_recipes.DiscoverRecipesInputData;

/**
 * The Controller for the Discover Recipes use case.
 */
public class DiscoverRecipesController {

    private final DiscoverRecipesInputBoundary discoverRecipesInteractor;

    /**
     * Creates the controller.
     *
     * @param discoverRecipesInteractor the use case to run
     */
    public DiscoverRecipesController(DiscoverRecipesInputBoundary discoverRecipesInteractor) {
        this.discoverRecipesInteractor = discoverRecipesInteractor;
    }

    /**
     * Runs the Discover Recipes use case.
     *
     * @param keyword the meal name or keyword the user typed
     */
    public void execute(String keyword) {
        discoverRecipesInteractor.execute(new DiscoverRecipesInputData(keyword));
    }
}
