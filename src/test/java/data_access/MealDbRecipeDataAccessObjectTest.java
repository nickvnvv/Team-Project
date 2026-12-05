package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.Ingredient;
import entity.Recipe;
import entity.RecipeFactory;
import use_case.discover_recipes.RecipeApiException;

/**
 * Tests the JSON adapter part of the MealDB DAO with a recorded response; no network is used.
 */
class MealDbRecipeDataAccessObjectTest {

    // Trimmed from a real response of search.php?s=arrabiata.
    private static final String ARRABIATA = "{\"meals\":[{\"idMeal\":\"52771\",\"strMeal\":\"Spicy Arrabiata Penne\","
            + "\"strCategory\":\"Vegetarian\",\"strInstructions\":\"Bring a large pot of water to a boil.\","
            + "\"strIngredient1\":\"penne rigate\",\"strMeasure1\":\"1 pound\","
            + "\"strIngredient2\":\"olive oil\",\"strMeasure2\":\"1/4 cup\","
            + "\"strIngredient3\":\"chopped tomatoes\",\"strMeasure3\":\"1 tin \","
            + "\"strIngredient4\":\"Parmigiano-Reggiano\",\"strMeasure4\":\"sprinkling\","
            + "\"strIngredient5\":\"\",\"strMeasure5\":\"\",\"strIngredient6\":null,\"strMeasure6\":null}]}";

    private final MealDbRecipeDataAccessObject dao = new MealDbRecipeDataAccessObject(new RecipeFactory());

    @Test
    void adaptsMealJsonIntoRecipe() throws RecipeApiException {
        final List<Recipe> recipes = dao.parseMeals(ARRABIATA);

        assertEquals(1, recipes.size());
        final Recipe recipe = recipes.get(0);
        assertEquals("mealdb-52771", recipe.getRecipeId());
        assertEquals("Spicy Arrabiata Penne", recipe.getName());
        assertEquals("Vegetarian", recipe.getCategory());
        assertEquals("TheMealDB", recipe.getSource());
        assertEquals(0, recipe.getPreparationTimeMinutes());
        assertEquals(4, recipe.getIngredients().size());
        assertEquals("olive oil", recipe.getIngredients().get(1).getName());
        assertEquals(0.25, recipe.getIngredients().get(1).getQuantity());
        assertEquals("cup", recipe.getIngredients().get(1).getUnit());
        assertEquals("sprinkling", recipe.getIngredients().get(3).getUnit());
    }

    @Test
    void nullMealsMeansNoResults() throws RecipeApiException {
        assertTrue(dao.parseMeals("{\"meals\":null}").isEmpty());
    }

    @Test
    void invalidJsonThrowsApiException() {
        assertThrows(RecipeApiException.class, () -> dao.parseMeals("<html>error</html>"));
    }

    @Test
    void parsesMeasures() {
        final Ingredient mixed = MealDbRecipeDataAccessObject.toIngredient("flour", "1 1/2 cups");
        assertEquals(1.5, mixed.getQuantity());
        assertEquals("cups", mixed.getUnit());

        final Ingredient attached = MealDbRecipeDataAccessObject.toIngredient("beef", "200g");
        assertEquals(200, attached.getQuantity());
        assertEquals("g", attached.getUnit());

        final Ingredient zeroDenominator = MealDbRecipeDataAccessObject.toIngredient("salt", "1/0 tsp");
        assertEquals(0, zeroDenominator.getQuantity());
    }

    @Test
    void foreignIdIsNotLookedUp() throws RecipeApiException {
        assertNull(dao.findExternalById("seed-pancakes"));
    }
}
