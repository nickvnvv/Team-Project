package use_case.categorize_recipes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import entity.Ingredient;
import entity.Recipe;
import entity.RecipeCollection;
import entity.RecipeFactory;
import use_case.RecipeSummary;

class CategorizeRecipeInteractorTest {

    private final RecipeFactory factory = new RecipeFactory();
    private final Recipe pancakes = factory.create("Pancakes", List.of(new Ingredient("flour", 1, "cup")),
            "Mix and fry.", 20, "", "User");
    private final Recipe salad = factory.create("Salad", List.of(new Ingredient("tomato", 2, "")),
            "Chop and toss.", 15, " lunch ", "TheMealDB");
    private final FakeRecipeDataAccessObject repository = new FakeRecipeDataAccessObject(List.of(pancakes, salad));

    @Test
    void assignsTrimmedCategoryAndPreservesRecipeDetails() {
        final CategorizeRecipeInputData input =
                new CategorizeRecipeInputData(pancakes.getRecipeId(), " Breakfast ", "");
        final String confirmation = "Updated the category for \"Pancakes\" to \"Breakfast\".";
        expectSuccess(interactor -> interactor.execute(input), confirmation,
                List.of(pancakes.getRecipeId(), salad.getRecipeId()));

        final Recipe updated = repository.getRecipe(pancakes.getRecipeId());
        assertNotSame(pancakes, updated);
        assertEquals("", pancakes.getCategory());
        assertEquals("Breakfast", updated.getCategory());
        assertEquals(pancakes.getRecipeId(), updated.getRecipeId());
        assertEquals(pancakes.getName(), updated.getName());
        assertEquals(pancakes.getIngredients(), updated.getIngredients());
        assertEquals(pancakes.getInstructions(), updated.getInstructions());
        assertEquals(pancakes.getPreparationTimeMinutes(), updated.getPreparationTimeMinutes());
        assertEquals(pancakes.getSource(), updated.getSource());
        assertEquals(salad, repository.getRecipe(salad.getRecipeId()));
    }

    @Test
    void changingCategoryRemovesRecipeFromActiveFilter() {
        final CategorizeRecipeInputData input = new CategorizeRecipeInputData(salad.getRecipeId(), "Dinner", "Lunch");
        expectSuccess(interactor -> interactor.execute(input), "Updated the category for \"Salad\" to \"Dinner\".",
                List.of());

        expectSuccess(interactor -> interactor.filterByCategory("dinner"), "", List.of(salad.getRecipeId()));
    }

    @Test
    void filtersByWholeCategoryIgnoringCaseAndSurroundingWhitespace() {
        expectSuccess(interactor -> interactor.filterByCategory("  LUNCH "), "", List.of(salad.getRecipeId()));
        expectSuccess(interactor -> interactor.filterByCategory("lunc"), "No recipes found in category \"lunc\".",
                List.of());
    }

    @Test
    void blankOrNullFilterShowsAllSavedRecipesIncludingNewOnes() {
        final Recipe soup = factory.create("Soup", List.of(), "Simmer.", 30, "Lunch", "User");
        repository.recipes.add(soup);
        final List<String> ids = List.of(pancakes.getRecipeId(), salad.getRecipeId(), soup.getRecipeId());

        expectSuccess(interactor -> interactor.filterByCategory("  "), "", ids);
        expectSuccess(interactor -> interactor.filterByCategory(null), "", ids);
        expectSuccess(interactor -> interactor.filterByCategory("Lunch"), "",
                List.of(salad.getRecipeId(), soup.getRecipeId()));
    }

    @Test
    void showsEmptyCollectionMessage() {
        repository.recipes.remove(pancakes.getRecipeId());
        repository.recipes.remove(salad.getRecipeId());

        expectSuccess(interactor -> interactor.filterByCategory(""), "No saved recipes.", List.of());
    }

    @Test
    void rejectsMissingSelection() {
        expectFailure(null, "Breakfast", "Please select a saved recipe.");
        expectFailure("  ", "Breakfast", "Please select a saved recipe.");
    }

    @Test
    void rejectsBlankCategory() {
        expectFailure(pancakes.getRecipeId(), " \t ", "Please enter a category.");
        expectFailure(pancakes.getRecipeId(), null, "Please enter a category.");
    }

    @Test
    void rejectsMissingRecipe() {
        expectFailure("missing", "Breakfast", "The selected recipe no longer exists.");
    }

    @Test
    void reportsRecipeThatDisappearedBeforeUpdate() {
        repository.removeBeforeUpdate = true;

        expectFailure(pancakes.getRecipeId(), "Breakfast", "The selected recipe no longer exists.");
    }

    @Test
    void reportsWriteFailure() {
        repository.failWrite = true;

        expectFailure(pancakes.getRecipeId(), "Breakfast", "Could not save the category change. Please try again.");
    }

    private void expectSuccess(Consumer<CategorizeRecipeInputBoundary> operation, String message, List<String> ids) {
        final List<CategorizeRecipeOutputData> results = new ArrayList<>();
        final CategorizeRecipeOutputBoundary presenter = new CategorizeRecipeOutputBoundary() {
            @Override
            public void prepareSuccessView(CategorizeRecipeOutputData outputData) {
                results.add(outputData);
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };

        operation.accept(new CategorizeRecipeInteractor(repository, presenter, factory));

        assertEquals(1, results.size());
        assertEquals(message, results.get(0).getMessage());
        assertEquals(ids, results.get(0).getRecipes().stream().map(RecipeSummary::getRecipeId)
                .collect(Collectors.toList()));
        for (RecipeSummary summary : results.get(0).getRecipes()) {
            assertEquals(repository.getRecipe(summary.getRecipeId()).getCategory(), summary.getCategory());
        }
    }

    private void expectFailure(String recipeId, String category, String expectedMessage) {
        final List<String> errors = new ArrayList<>();
        final CategorizeRecipeOutputBoundary presenter = new CategorizeRecipeOutputBoundary() {
            @Override
            public void prepareSuccessView(CategorizeRecipeOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                errors.add(errorMessage);
            }
        };

        final CategorizeRecipeInputData input = new CategorizeRecipeInputData(recipeId, category, "");
        new CategorizeRecipeInteractor(repository, presenter, factory).execute(input);

        assertEquals(List.of(expectedMessage), errors);
        final Recipe current = repository.getRecipe(pancakes.getRecipeId());
        if (!repository.removeBeforeUpdate) {
            assertEquals(pancakes, current);
        }
    }

    private static final class FakeRecipeDataAccessObject implements CategorizeRecipeDataAccessInterface {

        private final RecipeCollection recipes;
        private boolean removeBeforeUpdate;
        private boolean failWrite;

        private FakeRecipeDataAccessObject(List<Recipe> recipes) {
            this.recipes = new RecipeCollection(recipes);
        }

        @Override
        public Recipe getRecipe(String recipeId) {
            return recipes.findById(recipeId);
        }

        @Override
        public boolean updateRecipe(Recipe recipe) {
            if (failWrite) {
                throw new UncheckedIOException(new IOException("Test write failure"));
            }
            if (removeBeforeUpdate) {
                recipes.remove(recipe.getRecipeId());
            }
            final boolean exists = getRecipe(recipe.getRecipeId()) != null;
            if (exists) {
                recipes.add(recipe);
            }
            return exists;
        }

        @Override
        public List<Recipe> getAllRecipes() {
            return recipes.getAll();
        }
    }
}
