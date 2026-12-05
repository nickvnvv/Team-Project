package use_case.search_recipes;

import java.util.List;

import entity.Recipe;

/**
 * The data access the Search Recipes use case needs: read access to every saved recipe.
 */
public interface SearchRecipesDataAccessInterface {

    /**
     * Returns every recipe saved in the user's collection.
     *
     * @return all saved recipes
     */
    List<Recipe> getAllRecipes();
}
