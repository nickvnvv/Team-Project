package use_case.add_recipe;

/**
 * The output of adding a recipe.
 */
public class AddRecipeOutputData {

    private final String recipeName;
    private final int ingredientCount;

    /**
     * Creates the output data.
     *
     * @param recipeName the name of the recipe that was saved
     * @param ingredientCount how many ingredients the saved recipe has
     */
    public AddRecipeOutputData(String recipeName, int ingredientCount) {
        this.recipeName = recipeName;
        this.ingredientCount = ingredientCount;
    }

    public String getRecipeName() {
        return recipeName;
    }

    public int getIngredientCount() {
        return ingredientCount;
    }
}
