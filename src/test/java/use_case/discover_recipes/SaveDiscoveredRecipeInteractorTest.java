package use_case.discover_recipes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import entity.Ingredient;
import entity.Recipe;
import entity.RecipeCollection;

class SaveDiscoveredRecipeInteractorTest {

    private final Recipe arrabiata = new Recipe("mealdb-52771", "Spicy Arrabiata Penne",
            List.of(new Ingredient("penne rigate", 1, "pound")), "Boil the pasta.", 0, "Vegetarian", "TheMealDB");

    // An in-memory stand-in for the file DAO.
    private final RecipeCollection savedRecipes = new RecipeCollection();
    private final SaveDiscoveredRecipeDataAccessInterface recipeRepository =
            new SaveDiscoveredRecipeDataAccessInterface() {
                @Override
                public boolean existsById(String recipeId) {
                    return savedRecipes.findById(recipeId) != null;
                }

                @Override
                public void save(Recipe recipe) {
                    savedRecipes.add(recipe);
                }
            };

    private List<String> saveExpectingFailure(FakeRecipeApi api, String recipeId) {
        final List<String> errors = new ArrayList<>();
        final SaveDiscoveredRecipeOutputBoundary failurePresenter = new SaveDiscoveredRecipeOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDiscoveredRecipeOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                errors.add(errorMessage);
            }
        };
        new SaveDiscoveredRecipeInteractor(api, recipeRepository, failurePresenter)
                .execute(new SaveDiscoveredRecipeInputData(recipeId));
        return errors;
    }

    @Test
    void successSavesRecipeIntoCollection() {
        final List<String> saved = new ArrayList<>();
        final SaveDiscoveredRecipeOutputBoundary successPresenter = new SaveDiscoveredRecipeOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveDiscoveredRecipeOutputData outputData) {
                saved.add(outputData.getRecipeName());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };

        new SaveDiscoveredRecipeInteractor(new FakeRecipeApi(List.of(arrabiata), false), recipeRepository,
                successPresenter).execute(new SaveDiscoveredRecipeInputData("mealdb-52771"));

        assertEquals(List.of("Spicy Arrabiata Penne"), saved);
        assertEquals("Spicy Arrabiata Penne", savedRecipes.findById("mealdb-52771").getName());
    }

    @Test
    void failureNothingSelected() {
        final FakeRecipeApi api = new FakeRecipeApi(List.of(arrabiata), false);

        assertEquals(List.of("Please select a recipe to save."), saveExpectingFailure(api, ""));
        assertTrue(api.getRequests().isEmpty());
    }

    @Test
    void failureAlreadySaved() {
        savedRecipes.add(arrabiata);

        assertEquals(List.of("\"Spicy Arrabiata Penne\" is already in your recipes."),
                saveExpectingFailure(new FakeRecipeApi(List.of(arrabiata), false), "mealdb-52771"));
        assertEquals(1, savedRecipes.getAll().size());
    }

    @Test
    void failureRecipeNoLongerAvailable() {
        assertEquals(List.of("That recipe is no longer available on TheMealDB."),
                saveExpectingFailure(new FakeRecipeApi(List.of(), false), "mealdb-52771"));
        assertTrue(savedRecipes.getAll().isEmpty());
    }

    @Test
    void failureApiUnavailable() {
        assertEquals(List.of(DiscoverRecipesInteractor.API_UNAVAILABLE_MESSAGE),
                saveExpectingFailure(new FakeRecipeApi(List.of(arrabiata), true), "mealdb-52771"));
        assertTrue(savedRecipes.getAll().isEmpty());
    }
}
