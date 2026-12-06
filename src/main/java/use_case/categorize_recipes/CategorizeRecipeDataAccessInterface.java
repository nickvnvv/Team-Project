package use_case.categorize_recipes;

import java.io.UncheckedIOException;
import java.util.List;

import entity.Recipe;

/** Access to the saved recipes used by Categorize Recipes. */
public interface CategorizeRecipeDataAccessInterface {

    /**
     * Finds a saved recipe by id.
     *
     * @param recipeId the id to look up
     * @return the saved recipe, or null when the id is missing
     */
    Recipe getRecipe(String recipeId);

    /**
     * Replaces a saved recipe with the same id and persists the change.
     *
     * @param recipe the updated recipe
     * @return true when the update was saved, or false when the id is missing
     * @throws UncheckedIOException if the update could not be written
     */
    boolean updateRecipe(Recipe recipe);

    /**
     * Returns the current saved recipes.
     *
     * @return all saved recipes in collection order
     */
    List<Recipe> getAllRecipes();
}
