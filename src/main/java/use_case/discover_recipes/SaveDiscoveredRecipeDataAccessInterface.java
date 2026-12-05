package use_case.discover_recipes;

import entity.Recipe;

/**
 * The data access needed to keep a discovered recipe: the user's own recipe collection.
 */
public interface SaveDiscoveredRecipeDataAccessInterface {

    /**
     * Returns whether the collection already contains a recipe with this id.
     *
     * @param recipeId the id to check
     * @return true if a recipe with this id is saved
     */
    boolean existsById(String recipeId);

    /**
     * Saves a recipe into the collection.
     *
     * @param recipe the recipe to save
     */
    void save(Recipe recipe);
}
