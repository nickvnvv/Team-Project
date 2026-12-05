package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class RecipeTest {

    private static Recipe pancakes() {
        return new Recipe("r1", "Fluffy Pancakes",
                List.of(new Ingredient("Flour", 1.5, "cup"), new Ingredient("Milk", 1, "cup")),
                "Mix and fry.", 20, "Breakfast", "User");
    }

    @Test
    void storesAllFields() {
        final Recipe recipe = pancakes();

        assertEquals("r1", recipe.getRecipeId());
        assertEquals("Fluffy Pancakes", recipe.getName());
        assertEquals(2, recipe.getIngredients().size());
        assertEquals("Flour", recipe.getIngredients().get(0).getName());
        assertEquals("Mix and fry.", recipe.getInstructions());
        assertEquals(20, recipe.getPreparationTimeMinutes());
        assertEquals("Breakfast", recipe.getCategory());
        assertEquals("User", recipe.getSource());
    }

    @Test
    void ingredientsAreCopiedAndUnmodifiable() {
        final List<Ingredient> ingredients = new ArrayList<>();
        ingredients.add(new Ingredient("Egg", 1, ""));
        final Recipe recipe = new Recipe("r2", "Boiled Egg", ingredients, "Boil.", 10, "", "User");

        ingredients.add(new Ingredient("Salt", 1, "pinch"));

        assertEquals(1, recipe.getIngredients().size());
        assertThrows(UnsupportedOperationException.class,
            () -> recipe.getIngredients().add(new Ingredient("Pepper", 1, "pinch")));
    }

    @Test
    void rejectsNullName() {
        assertThrows(NullPointerException.class,
            () -> new Recipe("r3", null, List.of(), "", 0, "", "User"));
    }

    @Test
    void matchesNameIgnoringCase() {
        assertTrue(pancakes().matches("PANCAKE"));
    }

    @Test
    void matchesIngredientNameIgnoringCaseAndWhitespace() {
        assertTrue(pancakes().matches("  milk "));
    }

    @Test
    void doesNotMatchUnrelatedQuery() {
        assertFalse(pancakes().matches("chocolate"));
    }
}
