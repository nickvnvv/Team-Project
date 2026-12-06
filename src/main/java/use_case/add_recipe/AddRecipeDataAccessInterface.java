package use_case.add_recipe;

import entity.Recipe;

/**
 * The data access needed to add a recipe: the user's own recipe collection.
 */
public interface AddRecipeDataAccessInterface {

    /**
     * Returns whether the collection already contains a recipe with this name, ignoring case.
     *
     * @param name the recipe name to check
     * @return true if a recipe with this name is saved
     */
    boolean existsByName(String name);

    /**
     * Saves a recipe into the collection.
     *
     * @param recipe the recipe to save
     */
    void save(Recipe recipe);
}
