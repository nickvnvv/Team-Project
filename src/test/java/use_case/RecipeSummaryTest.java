package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.Ingredient;
import entity.Recipe;

class RecipeSummaryTest {

    private final Recipe recipe = new Recipe("r1", "Lentil Soup", List.of(
            new Ingredient("red lentils", 1, "cup"),
            new Ingredient("lemon", 0.5, ""),
            new Ingredient("salt", 0, "pinch"),
            new Ingredient("water", 0, "")),
            "Simmer.", 35, "Soup", "User");

    @Test
    void copiesRecipeFields() {
        final RecipeSummary summary = RecipeSummary.fromRecipe(recipe);

        assertEquals("r1", summary.getRecipeId());
        assertEquals("Lentil Soup", summary.getName());
        assertEquals("Soup", summary.getCategory());
        assertEquals(35, summary.getPreparationTimeMinutes());
        assertEquals("Simmer.", summary.getInstructions());
        assertEquals("User", summary.getSource());
    }

    @Test
    void describesIngredientsSkippingMissingQuantityAndUnit() {
        assertEquals(List.of("1 cup red lentils", "0.5 lemon", "pinch salt", "water"),
                RecipeSummary.fromRecipe(recipe).getIngredientLines());
    }

    @Test
    void fromRecipesKeepsOrder() {
        final Recipe other = new Recipe("r2", "Toast", List.of(), "", 0, "", "User");

        final List<RecipeSummary> summaries = RecipeSummary.fromRecipes(List.of(other, recipe));

        assertEquals("Toast", summaries.get(0).getName());
        assertEquals("Lentil Soup", summaries.get(1).getName());
    }
}
