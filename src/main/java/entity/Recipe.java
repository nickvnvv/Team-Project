package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * A recipe in the user's collection, independent of how it is displayed or stored.
 */
public class Recipe {

    private final String recipeId;
    private final String name;
    private final List<Ingredient> ingredients;
    private final String instructions;
    private final int preparationTimeMinutes;
    private final String category;
    private final String source;

    /**
     * Creates a new recipe. Prefer {@link RecipeFactory} over calling this directly.
     *
     * @param recipeId a unique identifier for this recipe
     * @param name the recipe name
     * @param ingredients the ingredients the recipe needs
     * @param instructions the cooking instructions
     * @param preparationTimeMinutes the preparation time in minutes, or 0 if unknown
     * @param category the category, for example "Dessert"; may be empty
     * @param source where the recipe came from, for example "User" or "TheMealDB"
     * @throws NullPointerException if any object argument is null
     */
    public Recipe(String recipeId, String name, List<Ingredient> ingredients, String instructions,
                  int preparationTimeMinutes, String category, String source) {
        this.recipeId = Objects.requireNonNull(recipeId, "recipeId");
        this.name = Objects.requireNonNull(name, "name");
        this.ingredients = Collections.unmodifiableList(new ArrayList<>(ingredients));
        this.instructions = Objects.requireNonNull(instructions, "instructions");
        this.preparationTimeMinutes = preparationTimeMinutes;
        this.category = Objects.requireNonNull(category, "category");
        this.source = Objects.requireNonNull(source, "source");
    }

    /**
     * Returns whether this recipe matches a search query. A recipe matches when its name,
     * or the name of any of its ingredients, contains the query, ignoring case and
     * surrounding whitespace.
     *
     * @param query the text to look for
     * @return true if the recipe name or an ingredient name contains the query
     */
    public boolean matches(String query) {
        final String needle = normalize(query);
        boolean found = normalize(name).contains(needle);
        for (Ingredient ingredient : ingredients) {
            found = found || normalize(ingredient.getName()).contains(needle);
        }
        return found;
    }

    private static String normalize(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }

    public String getRecipeId() {
        return recipeId;
    }

    public String getName() {
        return name;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public String getInstructions() {
        return instructions;
    }

    public int getPreparationTimeMinutes() {
        return preparationTimeMinutes;
    }

    public String getCategory() {
        return category;
    }

    public String getSource() {
        return source;
    }
}
