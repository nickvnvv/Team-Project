package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class RecipeFactoryTest {

    private final RecipeFactory factory = new RecipeFactory();
    private final List<Ingredient> ingredients = List.of(new Ingredient("egg", 2, ""));

    @Test
    void createGeneratesUniqueIds() {
        final Recipe first = factory.create("Omelette", ingredients, "Whisk and fry.", 10, "Breakfast", "User");
        final Recipe second = factory.create("Omelette", ingredients, "Whisk and fry.", 10, "Breakfast", "User");

        assertFalse(first.getRecipeId().isBlank());
        assertNotEquals(first.getRecipeId(), second.getRecipeId());
        assertEquals("Omelette", first.getName());
        assertEquals("Breakfast", first.getCategory());
    }

    @Test
    void createWithIdKeepsGivenId() {
        final Recipe recipe = factory.createWithId("mealdb-1", "Omelette", ingredients, "Fry.", 0, "", "TheMealDB");

        assertEquals("mealdb-1", recipe.getRecipeId());
        assertEquals("TheMealDB", recipe.getSource());
        assertEquals(1, recipe.getIngredients().size());
    }
}
