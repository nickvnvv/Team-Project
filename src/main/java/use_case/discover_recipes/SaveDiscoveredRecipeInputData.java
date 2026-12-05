package use_case.discover_recipes;

/**
 * The input for saving a discovered recipe into the user's collection.
 */
public class SaveDiscoveredRecipeInputData {

    private final String recipeId;

    /**
     * Creates the input data.
     *
     * @param recipeId the id of the discovered recipe to save; empty if none is selected
     */
    public SaveDiscoveredRecipeInputData(String recipeId) {
        this.recipeId = recipeId;
    }

    public String getRecipeId() {
        return recipeId;
    }
}
