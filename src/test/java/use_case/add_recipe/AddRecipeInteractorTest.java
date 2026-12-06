package use_case.add_recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import entity.Ingredient;
import entity.Recipe;
import entity.RecipeCollection;
import entity.RecipeFactory;

class AddRecipeInteractorTest {

    private final RecipeFactory factory = new RecipeFactory();

    // An in-memory stand-in for the file DAO.
    private final RecipeCollection savedRecipes = new RecipeCollection();
    private final AddRecipeDataAccessInterface recipeRepository = new AddRecipeDataAccessInterface() {
        @Override
        public boolean existsByName(String name) {
            boolean found = false;
            for (Recipe recipe : savedRecipes.getAll()) {
                found = found || recipe.getName().equalsIgnoreCase(name.trim());
            }
            return found;
        }

        @Override
        public void save(Recipe recipe) {
            savedRecipes.add(recipe);
        }
    };

    /**
     * Runs the interactor, fails on an error, and returns the one recipe it saved.
     */
    private Recipe addExpectingSuccess(AddRecipeInputData inputData) {
        final List<AddRecipeOutputData> outputs = new ArrayList<>();
        final AddRecipeOutputBoundary successPresenter = new AddRecipeOutputBoundary() {
            @Override
            public void prepareSuccessView(AddRecipeOutputData outputData) {
                outputs.add(outputData);
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };
        new AddRecipeInteractor(recipeRepository, successPresenter, factory).execute(inputData);

        assertEquals(1, outputs.size());
        assertEquals(1, savedRecipes.getAll().size());
        final Recipe saved = savedRecipes.getAll().get(0);
        assertEquals(saved.getName(), outputs.get(0).getRecipeName());
        assertEquals(saved.getIngredients().size(), outputs.get(0).getIngredientCount());
        return saved;
    }

    /**
     * Runs the interactor, fails on success, and returns the error messages it reported.
     */
    private List<String> addExpectingFailure(AddRecipeInputData inputData) {
        final int sizeBefore = savedRecipes.getAll().size();
        final List<String> errors = new ArrayList<>();
        final AddRecipeOutputBoundary failurePresenter = new AddRecipeOutputBoundary() {
            @Override
            public void prepareSuccessView(AddRecipeOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                errors.add(errorMessage);
            }
        };
        new AddRecipeInteractor(recipeRepository, failurePresenter, factory).execute(inputData);

        assertEquals(sizeBefore, savedRecipes.getAll().size());
        return errors;
    }

    private static AddRecipeInputData input(String name, List<String> ingredients, String instructions,
                                            String preparationTime) {
        return new AddRecipeInputData(name, ingredients, instructions, preparationTime, "Breakfast");
    }

    private static AddRecipeInputData pancakesWithTime(String preparationTime) {
        return input("Pancakes", List.of("2 cup flour"), "Mix and fry.", preparationTime);
    }

    private static void assertIngredient(Ingredient ingredient, String name, double quantity, String unit) {
        assertEquals(name, ingredient.getName());
        assertEquals(quantity, ingredient.getQuantity());
        assertEquals(unit, ingredient.getUnit());
    }

    @Test
    void successSavesUserRecipeWithAllFields() {
        final Recipe saved = addExpectingSuccess(new AddRecipeInputData("Fluffy Pancakes",
                List.of("2 cup flour", "1 cup milk"), "Mix and fry.", "20", "Breakfast"));

        assertEquals("Fluffy Pancakes", saved.getName());
        assertEquals("Mix and fry.", saved.getInstructions());
        assertEquals(20, saved.getPreparationTimeMinutes());
        assertEquals("Breakfast", saved.getCategory());
        assertEquals(AddRecipeInteractor.SOURCE_USER, saved.getSource());
        assertFalse(saved.getRecipeId().isEmpty());
        assertIngredient(saved.getIngredients().get(0), "flour", 2, "cup");
        assertIngredient(saved.getIngredients().get(1), "milk", 1, "cup");
    }

    @Test
    void successParsesEveryIngredientLineShape() {
        final Recipe saved = addExpectingSuccess(input("Cake", List.of("1.5 cup brown sugar", "3 eggs",
                "1/2 tsp vanilla", "salt to taste", "2", "1/0 cup water"), "Bake.", "45"));

        final List<Ingredient> ingredients = saved.getIngredients();
        assertIngredient(ingredients.get(0), "brown sugar", 1.5, "cup");
        assertIngredient(ingredients.get(1), "eggs", 3, "");
        assertIngredient(ingredients.get(2), "vanilla", 0.5, "tsp");
        assertIngredient(ingredients.get(3), "salt to taste", 0, "");
        assertIngredient(ingredients.get(4), "2", 0, "");
        assertIngredient(ingredients.get(5), "1/0 cup water", 0, "");
    }

    @Test
    void successTrimsInputAndSkipsBlankIngredientLines() {
        final Recipe saved = addExpectingSuccess(new AddRecipeInputData("  Toast  ",
                List.of("", "  1 slice bread  ", "   "), "  Toast it.  ", " 5 ", "  Snack "));

        assertEquals("Toast", saved.getName());
        assertEquals("Toast it.", saved.getInstructions());
        assertEquals(5, saved.getPreparationTimeMinutes());
        assertEquals("Snack", saved.getCategory());
        assertEquals(1, saved.getIngredients().size());
        assertIngredient(saved.getIngredients().get(0), "bread", 1, "slice");
    }

    @Test
    void successAllowsBlankCategory() {
        final Recipe saved = addExpectingSuccess(new AddRecipeInputData("Toast", List.of("1 slice bread"),
                "Toast it.", "5", "   "));

        assertEquals("", saved.getCategory());
    }

    @Test
    void failureBlankName() {
        assertEquals(List.of(AddRecipeInteractor.MISSING_NAME_MESSAGE),
                addExpectingFailure(input("   ", List.of("2 cup flour"), "Mix.", "10")));
    }

    @Test
    void failureNoIngredients() {
        assertEquals(List.of(AddRecipeInteractor.MISSING_INGREDIENTS_MESSAGE),
                addExpectingFailure(input("Pancakes", List.of(), "Mix.", "10")));
    }

    @Test
    void failureOnlyBlankIngredientLines() {
        assertEquals(List.of(AddRecipeInteractor.MISSING_INGREDIENTS_MESSAGE),
                addExpectingFailure(input("Pancakes", List.of("", "  "), "Mix.", "10")));
    }

    @Test
    void failureBlankInstructions() {
        assertEquals(List.of(AddRecipeInteractor.MISSING_INSTRUCTIONS_MESSAGE),
                addExpectingFailure(input("Pancakes", List.of("2 cup flour"), "  ", "10")));
    }

    @Test
    void failurePreparationTimeNotNumeric() {
        assertEquals(List.of(AddRecipeInteractor.INVALID_TIME_MESSAGE), addExpectingFailure(pancakesWithTime("ten")));
    }

    @Test
    void failurePreparationTimeBlank() {
        assertEquals(List.of(AddRecipeInteractor.INVALID_TIME_MESSAGE), addExpectingFailure(pancakesWithTime(" ")));
    }

    @Test
    void failurePreparationTimeZero() {
        assertEquals(List.of(AddRecipeInteractor.INVALID_TIME_MESSAGE), addExpectingFailure(pancakesWithTime("0")));
    }

    @Test
    void failurePreparationTimeNegative() {
        assertEquals(List.of(AddRecipeInteractor.INVALID_TIME_MESSAGE), addExpectingFailure(pancakesWithTime("-5")));
    }

    @Test
    void failurePreparationTimeNotWhole() {
        assertEquals(List.of(AddRecipeInteractor.INVALID_TIME_MESSAGE), addExpectingFailure(pancakesWithTime("2.5")));
    }

    @Test
    void failureDuplicateNameIgnoringCase() {
        savedRecipes.add(factory.create("Pancakes", List.of(new Ingredient("flour", 2, "cup")), "Mix.", 10,
                "Breakfast", "User"));

        assertEquals(List.of("A recipe named \"PANCAKES\" already exists."),
                addExpectingFailure(input("  PANCAKES ", List.of("1 cup milk"), "Mix.", "15")));
    }
}
