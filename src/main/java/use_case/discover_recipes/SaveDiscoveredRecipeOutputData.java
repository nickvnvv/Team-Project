package use_case.discover_recipes;

/**
 * The output of saving a discovered recipe.
 */
public class SaveDiscoveredRecipeOutputData {

    private final String recipeName;

    /**
     * Creates the output data.
     *
     * @param recipeName the name of the recipe that was saved
     */
    public SaveDiscoveredRecipeOutputData(String recipeName) {
        this.recipeName = recipeName;
    }

    public String getRecipeName() {
        return recipeName;
    }
}
