package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The user's collection of saved recipes, kept in insertion order and keyed by recipe id.
 */
public class RecipeCollection {

    private final Map<String, Recipe> recipes = new LinkedHashMap<>();

    /**
     * Creates an empty collection.
     */
    public RecipeCollection() {
        this(Collections.emptyList());
    }

    /**
     * Creates a collection containing the given recipes.
     *
     * @param initialRecipes the recipes to start with
     */
    public RecipeCollection(List<Recipe> initialRecipes) {
        for (Recipe recipe : initialRecipes) {
            add(recipe);
        }
    }

    /**
     * Adds a recipe. A recipe with the same id as an existing one replaces it.
     *
     * @param recipe the recipe to add
     */
    public void add(Recipe recipe) {
        recipes.put(recipe.getRecipeId(), recipe);
    }

    /**
     * Removes the recipe with the given id.
     *
     * @param recipeId the id of the recipe to remove
     * @return true if a recipe was removed
     */
    public boolean remove(String recipeId) {
        return recipes.remove(recipeId) != null;
    }

    /**
     * Returns the recipe with the given id.
     *
     * @param recipeId the id to look up
     * @return the recipe, or null if there is none with that id
     */
    public Recipe findById(String recipeId) {
        return recipes.get(recipeId);
    }

    /**
     * Returns every recipe in the collection.
     *
     * @return a new list of all recipes, in insertion order
     */
    public List<Recipe> getAll() {
        return new ArrayList<>(recipes.values());
    }

    /**
     * Returns the recipes that match a query.
     *
     * @param query the text to look for in recipe and ingredient names
     * @return the matching recipes, in insertion order
     * @see Recipe#matches(String)
     */
    public List<Recipe> search(String query) {
        final List<Recipe> matches = new ArrayList<>();
        for (Recipe recipe : recipes.values()) {
            if (recipe.matches(query)) {
                matches.add(recipe);
            }
        }
        return matches;
    }
}
