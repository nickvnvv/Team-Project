package interface_adapter.discover_recipes;

import use_case.discover_recipes.SaveDiscoveredRecipeInputBoundary;
import use_case.discover_recipes.SaveDiscoveredRecipeInputData;

/**
 * The Controller for saving a discovered recipe into the user's collection.
 */
public class SaveDiscoveredRecipeController {

    private final SaveDiscoveredRecipeInputBoundary saveDiscoveredRecipeInteractor;

    /**
     * Creates the controller.
     *
     * @param saveDiscoveredRecipeInteractor the use case to run
     */
    public SaveDiscoveredRecipeController(SaveDiscoveredRecipeInputBoundary saveDiscoveredRecipeInteractor) {
        this.saveDiscoveredRecipeInteractor = saveDiscoveredRecipeInteractor;
    }

    /**
     * Saves the discovered recipe with the given id.
     *
     * @param recipeId the id of the selected discovered recipe; empty if none is selected
     */
    public void execute(String recipeId) {
        saveDiscoveredRecipeInteractor.execute(new SaveDiscoveredRecipeInputData(recipeId));
    }
}
