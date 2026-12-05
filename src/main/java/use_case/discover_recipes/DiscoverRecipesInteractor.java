package use_case.discover_recipes;

import java.util.List;

import entity.Recipe;
import use_case.RecipeSummary;

/**
 * The Discover Recipes interactor: finds new recipes in an external recipe database.
 * It only knows the database through {@link DiscoverRecipesDataAccessInterface}.
 */
public class DiscoverRecipesInteractor implements DiscoverRecipesInputBoundary {

    /** Shown when the external database cannot be reached. */
    public static final String API_UNAVAILABLE_MESSAGE =
            "TheMealDB is unavailable right now. Please check your internet connection and try again.";

    private final DiscoverRecipesDataAccessInterface recipeApi;
    private final DiscoverRecipesOutputBoundary discoverRecipesPresenter;

    /**
     * Creates the interactor.
     *
     * @param recipeApi the external recipe database
     * @param discoverRecipesPresenter where the results are sent
     */
    public DiscoverRecipesInteractor(DiscoverRecipesDataAccessInterface recipeApi,
                                     DiscoverRecipesOutputBoundary discoverRecipesPresenter) {
        this.recipeApi = recipeApi;
        this.discoverRecipesPresenter = discoverRecipesPresenter;
    }

    @Override
    public void execute(DiscoverRecipesInputData inputData) {
        final String keyword = inputData.getKeyword().trim();
        if (keyword.isEmpty()) {
            discoverRecipesPresenter.prepareFailView("Please enter a meal name or keyword.");
        }
        else {
            try {
                final List<Recipe> recipes = recipeApi.searchExternal(keyword);
                if (recipes.isEmpty()) {
                    discoverRecipesPresenter.prepareFailView("No recipes found on TheMealDB for \"" + keyword + "\".");
                }
                else {
                    discoverRecipesPresenter.prepareSuccessView(
                            new DiscoverRecipesOutputData(keyword, RecipeSummary.fromRecipes(recipes)));
                }
            }
            catch (RecipeApiException ex) {
                discoverRecipesPresenter.prepareFailView(API_UNAVAILABLE_MESSAGE);
            }
        }
    }
}
