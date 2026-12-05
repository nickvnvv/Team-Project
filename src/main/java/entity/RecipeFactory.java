package entity;

import java.util.List;
import java.util.UUID;

/**
 * Factory for creating {@link Recipe} objects (Factory pattern). Callers never have to
 * invent recipe ids themselves.
 */
public class RecipeFactory {

    /**
     * Creates a new recipe with a freshly generated unique id.
     *
     * @param name the recipe name
     * @param ingredients the ingredients the recipe needs
     * @param instructions the cooking instructions
     * @param preparationTimeMinutes the preparation time in minutes, or 0 if unknown
     * @param category the category; may be empty
     * @param source where the recipe came from
     * @return the new recipe
     */
    public Recipe create(String name, List<Ingredient> ingredients, String instructions,
                         int preparationTimeMinutes, String category, String source) {
        return createWithId(UUID.randomUUID().toString(), name, ingredients, instructions,
                preparationTimeMinutes, category, source);
    }

    /**
     * Creates a recipe with a known id, for example when loading saved recipes or
     * importing recipes from an external source.
     *
     * @param recipeId the id to use
     * @param name the recipe name
     * @param ingredients the ingredients the recipe needs
     * @param instructions the cooking instructions
     * @param preparationTimeMinutes the preparation time in minutes, or 0 if unknown
     * @param category the category; may be empty
     * @param source where the recipe came from
     * @return the new recipe
     */
    public Recipe createWithId(String recipeId, String name, List<Ingredient> ingredients, String instructions,
                               int preparationTimeMinutes, String category, String source) {
        return new Recipe(recipeId, name, ingredients, instructions, preparationTimeMinutes, category, source);
    }
}
