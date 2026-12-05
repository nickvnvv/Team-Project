package use_case.discover_recipes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import entity.Ingredient;
import entity.Recipe;
import entity.RecipeFactory;
import use_case.RecipeSummary;

class DiscoverRecipesInteractorTest {

    private final RecipeFactory factory = new RecipeFactory();
    private final List<Recipe> mealDbRecipes = List.of(
            factory.createWithId("mealdb-52771", "Spicy Arrabiata Penne",
                    List.of(new Ingredient("penne rigate", 1, "pound"), new Ingredient("garlic", 3, "cloves")),
                    "Boil the pasta.", 0, "Vegetarian", "TheMealDB"),
            factory.createWithId("mealdb-52982", "Spaghetti alla Carbonara",
                    List.of(new Ingredient("spaghetti", 320, "g")), "Fry the pancetta.", 0, "Pasta", "TheMealDB"));

    private static DiscoverRecipesOutputBoundary failurePresenter(List<String> errors) {
        return new DiscoverRecipesOutputBoundary() {
            @Override
            public void prepareSuccessView(DiscoverRecipesOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                errors.add(errorMessage);
            }
        };
    }

    @Test
    void successReturnsApiResultsAsSummaries() {
        final FakeRecipeApi api = new FakeRecipeApi(mealDbRecipes, false);
        final List<String> names = new ArrayList<>();
        final DiscoverRecipesOutputBoundary successPresenter = new DiscoverRecipesOutputBoundary() {
            @Override
            public void prepareSuccessView(DiscoverRecipesOutputData outputData) {
                assertEquals("pasta", outputData.getKeyword());
                for (RecipeSummary summary : outputData.getResults()) {
                    names.add(summary.getName());
                }
                assertEquals("mealdb-52771", outputData.getResults().get(0).getRecipeId());
                assertEquals(List.of("1 pound penne rigate", "3 cloves garlic"),
                        outputData.getResults().get(0).getIngredientLines());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };

        new DiscoverRecipesInteractor(api, successPresenter).execute(new DiscoverRecipesInputData("  pasta "));

        assertEquals(List.of("Spicy Arrabiata Penne", "Spaghetti alla Carbonara"), names);
        assertEquals(List.of("pasta"), api.getRequests());
    }

    @Test
    void failureBlankKeywordDoesNotCallApi() {
        final FakeRecipeApi api = new FakeRecipeApi(mealDbRecipes, false);
        final List<String> errors = new ArrayList<>();

        new DiscoverRecipesInteractor(api, failurePresenter(errors)).execute(new DiscoverRecipesInputData("   "));

        assertEquals(List.of("Please enter a meal name or keyword."), errors);
        assertTrue(api.getRequests().isEmpty());
    }

    @Test
    void failureNoResults() {
        final List<String> errors = new ArrayList<>();

        new DiscoverRecipesInteractor(new FakeRecipeApi(List.of(), false), failurePresenter(errors))
                .execute(new DiscoverRecipesInputData("zzqx"));

        assertEquals(List.of("No recipes found on TheMealDB for \"zzqx\"."), errors);
    }

    @Test
    void failureApiUnavailable() {
        final List<String> errors = new ArrayList<>();

        new DiscoverRecipesInteractor(new FakeRecipeApi(mealDbRecipes, true), failurePresenter(errors))
                .execute(new DiscoverRecipesInputData("pasta"));

        assertEquals(List.of(DiscoverRecipesInteractor.API_UNAVAILABLE_MESSAGE), errors);
    }
}
