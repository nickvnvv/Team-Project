package interface_adapter.categorize_recipes;

import use_case.categorize_recipes.CategorizeRecipeInputBoundary;
import use_case.categorize_recipes.CategorizeRecipeInputData;

/** The Controller for Categorize Recipes. */
public class CategorizeRecipeController {

    private final CategorizeRecipeInputBoundary categorizeRecipeInteractor;

    /**
     * Creates the controller.
     *
     * @param categorizeRecipeInteractor the use case to run
     */
    public CategorizeRecipeController(CategorizeRecipeInputBoundary categorizeRecipeInteractor) {
        this.categorizeRecipeInteractor = categorizeRecipeInteractor;
    }

    /**
     * Updates a saved recipe's category.
     *
     * @param recipeId the selected recipe id
     * @param category the category to assign
     * @param categoryFilter the active filter
     */
    public void execute(String recipeId, String category, String categoryFilter) {
        categorizeRecipeInteractor.execute(new CategorizeRecipeInputData(recipeId, category, categoryFilter));
    }

    /**
     * Loads the saved recipes matching a category.
     *
     * @param categoryFilter the category to match, or blank to show all recipes
     */
    public void filterByCategory(String categoryFilter) {
        categorizeRecipeInteractor.filterByCategory(categoryFilter);
    }
}
