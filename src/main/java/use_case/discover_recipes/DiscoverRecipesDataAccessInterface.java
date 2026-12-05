package use_case.discover_recipes;

import java.util.List;

import entity.Recipe;

/**
 * The data access the Discover Recipes use case needs: read access to an external
 * recipe database.
 */
public interface DiscoverRecipesDataAccessInterface {

    /**
     * Searches the external database for recipes whose name contains the keyword.
     *
     * @param keyword the keyword to search for
     * @return the recipes found; empty if there are none
     * @throws RecipeApiException if the external database cannot be reached or answers badly
     */
    List<Recipe> searchExternal(String keyword) throws RecipeApiException;

    /**
     * Looks up one recipe from the external database by the id it was given in
     * {@link #searchExternal(String)}.
     *
     * @param recipeId the id of a discovered recipe
     * @return the recipe, or null if the external database has no such recipe
     * @throws RecipeApiException if the external database cannot be reached or answers badly
     */
    Recipe findExternalById(String recipeId) throws RecipeApiException;
}
