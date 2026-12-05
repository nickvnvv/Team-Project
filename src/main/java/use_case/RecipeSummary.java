package use_case;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.StringJoiner;

import entity.Ingredient;
import entity.Recipe;

/**
 * A plain, read-only copy of a recipe that use cases hand to presenters, so that outer
 * layers never receive entity objects.
 */
public final class RecipeSummary {

    private final String recipeId;
    private final String name;
    private final String category;
    private final int preparationTimeMinutes;
    private final List<String> ingredientLines;
    private final String instructions;
    private final String source;

    private RecipeSummary(Recipe recipe) {
        this.recipeId = recipe.getRecipeId();
        this.name = recipe.getName();
        this.category = recipe.getCategory();
        this.preparationTimeMinutes = recipe.getPreparationTimeMinutes();
        final List<String> lines = new ArrayList<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            lines.add(describe(ingredient));
        }
        this.ingredientLines = Collections.unmodifiableList(lines);
        this.instructions = recipe.getInstructions();
        this.source = recipe.getSource();
    }

    /**
     * Creates a summary of the given recipe.
     *
     * @param recipe the recipe to summarize
     * @return the summary
     */
    public static RecipeSummary fromRecipe(Recipe recipe) {
        return new RecipeSummary(recipe);
    }

    /**
     * Creates summaries of the given recipes, in the same order.
     *
     * @param recipes the recipes to summarize
     * @return one summary per recipe
     */
    public static List<RecipeSummary> fromRecipes(List<Recipe> recipes) {
        final List<RecipeSummary> summaries = new ArrayList<>();
        for (Recipe recipe : recipes) {
            summaries.add(fromRecipe(recipe));
        }
        return summaries;
    }

    /**
     * Describes an ingredient as one line, for example "1.5 cup flour" or "pinch salt".
     *
     * @param ingredient the ingredient to describe
     * @return the description
     */
    private static String describe(Ingredient ingredient) {
        final StringJoiner line = new StringJoiner(" ");
        if (ingredient.getQuantity() > 0) {
            line.add(BigDecimal.valueOf(ingredient.getQuantity()).stripTrailingZeros().toPlainString());
        }
        if (!ingredient.getUnit().isBlank()) {
            line.add(ingredient.getUnit());
        }
        line.add(ingredient.getName());
        return line.toString();
    }

    public String getRecipeId() {
        return recipeId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getPreparationTimeMinutes() {
        return preparationTimeMinutes;
    }

    public List<String> getIngredientLines() {
        return ingredientLines;
    }

    public String getInstructions() {
        return instructions;
    }

    public String getSource() {
        return source;
    }
}
