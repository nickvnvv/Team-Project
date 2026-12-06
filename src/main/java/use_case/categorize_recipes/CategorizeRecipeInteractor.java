package use_case.categorize_recipes;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.stream.Collectors;

import entity.Recipe;
import entity.RecipeFactory;
import use_case.RecipeSummary;

/** Updates a saved recipe's category and lists the recipes matching a category. */
public class CategorizeRecipeInteractor implements CategorizeRecipeInputBoundary {

    private static final String MISSING_RECIPE_MESSAGE = "The selected recipe no longer exists.";
    private final CategorizeRecipeDataAccessInterface recipeDataAccessObject;
    private final CategorizeRecipeOutputBoundary categorizeRecipePresenter;
    private final RecipeFactory recipeFactory;

    /**
     * Creates the interactor.
     *
     * @param recipeDataAccessObject the user's saved recipes
     * @param categorizeRecipePresenter where results are sent
     * @param recipeFactory the factory used to replace a recipe under its original id
     */
    public CategorizeRecipeInteractor(CategorizeRecipeDataAccessInterface recipeDataAccessObject,
                                       CategorizeRecipeOutputBoundary categorizeRecipePresenter,
                                       RecipeFactory recipeFactory) {
        this.recipeDataAccessObject = recipeDataAccessObject;
        this.categorizeRecipePresenter = categorizeRecipePresenter;
        this.recipeFactory = recipeFactory;
    }

    @Override
    public void execute(CategorizeRecipeInputData inputData) {
        final String recipeId = inputData.getRecipeId();
        final String category = strip(inputData.getCategory());
        if (recipeId == null || recipeId.isBlank()) {
            categorizeRecipePresenter.prepareFailView("Please select a saved recipe.");
        }
        else if (category.isEmpty()) {
            categorizeRecipePresenter.prepareFailView("Please enter a category.");
        }
        else {
            final Recipe recipe = recipeDataAccessObject.getRecipe(recipeId);
            if (recipe == null) {
                categorizeRecipePresenter.prepareFailView(MISSING_RECIPE_MESSAGE);
            }
            else {
                updateCategory(recipe, category, strip(inputData.getCategoryFilter()));
            }
        }
    }

    @Override
    public void filterByCategory(String categoryFilter) {
        final String filter = strip(categoryFilter);
        final List<RecipeSummary> recipes = matchingRecipes(filter);
        String message = "";
        if (recipes.isEmpty()) {
            if (filter.isEmpty()) {
                message = "No saved recipes.";
            }
            else {
                message = "No recipes found in category \"" + filter + "\".";
            }
        }
        categorizeRecipePresenter.prepareSuccessView(new CategorizeRecipeOutputData(recipes, message));
    }

    private void updateCategory(Recipe recipe, String category, String filter) {
        final Recipe updatedRecipe = recipeFactory.createWithId(recipe.getRecipeId(), recipe.getName(),
                recipe.getIngredients(), recipe.getInstructions(), recipe.getPreparationTimeMinutes(),
                category, recipe.getSource());
        try {
            if (recipeDataAccessObject.updateRecipe(updatedRecipe)) {
                final String message = "Updated the category for \"" + recipe.getName() + "\" to \"" + category + "\".";
                categorizeRecipePresenter.prepareSuccessView(new CategorizeRecipeOutputData(matchingRecipes(filter),
                        message));
            }
            else {
                categorizeRecipePresenter.prepareFailView(MISSING_RECIPE_MESSAGE);
            }
        }
        catch (UncheckedIOException exception) {
            categorizeRecipePresenter.prepareFailView("Could not save the category change. Please try again.");
        }
    }

    private List<RecipeSummary> matchingRecipes(String filter) {
        final List<Recipe> matches = recipeDataAccessObject.getAllRecipes().stream()
                .filter(recipe -> filter.isEmpty() || recipe.getCategory().strip().equalsIgnoreCase(filter))
                .collect(Collectors.toList());
        return RecipeSummary.fromRecipes(matches);
    }

    private static String strip(String text) {
        String stripped = "";
        if (text != null) {
            stripped = text.strip();
        }
        return stripped;
    }
}
