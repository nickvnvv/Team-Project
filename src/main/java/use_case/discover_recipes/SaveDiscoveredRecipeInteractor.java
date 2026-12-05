package use_case.discover_recipes;

import entity.Recipe;

/**
 * Saves a recipe found by Discover Recipes into the user's own collection. The full
 * recipe is fetched again from the external database by id, so no state is kept between
 * the discovery and the save.
 */
public class SaveDiscoveredRecipeInteractor implements SaveDiscoveredRecipeInputBoundary {

    private final DiscoverRecipesDataAccessInterface recipeApi;
    private final SaveDiscoveredRecipeDataAccessInterface recipeDataAccessObject;
    private final SaveDiscoveredRecipeOutputBoundary saveDiscoveredRecipePresenter;

    /**
     * Creates the interactor.
     *
     * @param recipeApi the external recipe database
     * @param recipeDataAccessObject the user's recipe collection
     * @param saveDiscoveredRecipePresenter where the result is sent
     */
    public SaveDiscoveredRecipeInteractor(DiscoverRecipesDataAccessInterface recipeApi,
                                          SaveDiscoveredRecipeDataAccessInterface recipeDataAccessObject,
                                          SaveDiscoveredRecipeOutputBoundary saveDiscoveredRecipePresenter) {
        this.recipeApi = recipeApi;
        this.recipeDataAccessObject = recipeDataAccessObject;
        this.saveDiscoveredRecipePresenter = saveDiscoveredRecipePresenter;
    }

    @Override
    public void execute(SaveDiscoveredRecipeInputData inputData) {
        final String recipeId = inputData.getRecipeId();
        if (recipeId.isBlank()) {
            saveDiscoveredRecipePresenter.prepareFailView("Please select a recipe to save.");
        }
        else {
            try {
                save(recipeApi.findExternalById(recipeId));
            }
            catch (RecipeApiException ex) {
                saveDiscoveredRecipePresenter.prepareFailView(DiscoverRecipesInteractor.API_UNAVAILABLE_MESSAGE);
            }
        }
    }

    private void save(Recipe recipe) {
        if (recipe == null) {
            saveDiscoveredRecipePresenter.prepareFailView("That recipe is no longer available on TheMealDB.");
        }
        else if (recipeDataAccessObject.existsById(recipe.getRecipeId())) {
            saveDiscoveredRecipePresenter.prepareFailView("\"" + recipe.getName() + "\" is already in your recipes.");
        }
        else {
            recipeDataAccessObject.save(recipe);
            saveDiscoveredRecipePresenter.prepareSuccessView(new SaveDiscoveredRecipeOutputData(recipe.getName()));
        }
    }
}
