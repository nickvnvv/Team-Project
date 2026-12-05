package use_case.search_recipes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import entity.Ingredient;
import entity.Recipe;
import entity.RecipeFactory;
import use_case.RecipeSummary;

class SearchRecipesInteractorTest {

    private final RecipeFactory factory = new RecipeFactory();

    private final List<Recipe> savedRecipes = List.of(
            factory.create("Fluffy Pancakes", List.of(new Ingredient("flour", 1.5, "cup"),
                    new Ingredient("milk", 1, "cup")), "Mix and fry.", 20, "Breakfast", "User"),
            factory.create("Greek Salad", List.of(new Ingredient("Tomato", 3, ""),
                    new Ingredient("feta cheese", 200, "g")), "Chop and toss.", 15, "Salad", "User"),
            factory.create("Tomato Soup", List.of(new Ingredient("canned tomatoes", 800, "g")),
                    "Simmer and blend.", 30, "Soup", "User"));

    // An in-memory stand-in for the file DAO: the interface has one method, so a lambda is enough.
    private final SearchRecipesDataAccessInterface recipeRepository = () -> savedRecipes;

    /**
     * Runs the interactor and returns the recipe names it reported, failing on an error.
     */
    private List<String> searchExpectingSuccess(String query) {
        final List<String> names = new ArrayList<>();
        final SearchRecipesOutputBoundary successPresenter = new SearchRecipesOutputBoundary() {
            @Override
            public void prepareSuccessView(SearchRecipesOutputData outputData) {
                assertEquals(query.trim(), outputData.getQuery());
                for (RecipeSummary summary : outputData.getResults()) {
                    names.add(summary.getName());
                }
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };
        new SearchRecipesInteractor(recipeRepository, successPresenter).execute(new SearchRecipesInputData(query));
        return names;
    }

    /**
     * Runs the interactor and returns the error message it reported, failing on success.
     */
    private List<String> searchExpectingFailure(String query) {
        final List<String> errors = new ArrayList<>();
        final SearchRecipesOutputBoundary failurePresenter = new SearchRecipesOutputBoundary() {
            @Override
            public void prepareSuccessView(SearchRecipesOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                errors.add(errorMessage);
            }
        };
        new SearchRecipesInteractor(recipeRepository, failurePresenter).execute(new SearchRecipesInputData(query));
        return errors;
    }

    @Test
    void successMatchesRecipeName() {
        assertEquals(List.of("Fluffy Pancakes"), searchExpectingSuccess("Pancakes"));
    }

    @Test
    void successMatchesIngredientName() {
        assertEquals(List.of("Greek Salad"), searchExpectingSuccess("feta"));
    }

    @Test
    void successIsCaseInsensitiveAndTrimsQuery() {
        assertEquals(List.of("Fluffy Pancakes"), searchExpectingSuccess("  MILK  "));
    }

    @Test
    void successReturnsEveryMatchByNameOrIngredient() {
        // "tomato" is an ingredient of the salad and both the name and an ingredient of the soup.
        assertEquals(List.of("Greek Salad", "Tomato Soup"), searchExpectingSuccess("tomato"));
    }

    @Test
    void successOutputContainsRecipeDetails() {
        final SearchRecipesOutputBoundary presenter = new SearchRecipesOutputBoundary() {
            @Override
            public void prepareSuccessView(SearchRecipesOutputData outputData) {
                final RecipeSummary pancakes = outputData.getResults().get(0);
                assertEquals("Breakfast", pancakes.getCategory());
                assertEquals(20, pancakes.getPreparationTimeMinutes());
                assertEquals(List.of("1.5 cup flour", "1 cup milk"), pancakes.getIngredientLines());
                assertEquals("Mix and fry.", pancakes.getInstructions());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };
        new SearchRecipesInteractor(recipeRepository, presenter).execute(new SearchRecipesInputData("pancakes"));
    }

    @Test
    void failureBlankQuery() {
        assertEquals(List.of("Please enter a recipe name or ingredient."), searchExpectingFailure(""));
    }

    @Test
    void failureWhitespaceOnlyQuery() {
        assertEquals(List.of("Please enter a recipe name or ingredient."), searchExpectingFailure("   "));
    }

    @Test
    void failureNoMatchingRecipes() {
        assertEquals(List.of("No recipes found for \"chicken\"."), searchExpectingFailure(" chicken "));
    }
}
