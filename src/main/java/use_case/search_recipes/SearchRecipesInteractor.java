package use_case.search_recipes;

import java.util.List;

import entity.Recipe;
import entity.RecipeCollection;
import use_case.RecipeSummary;

/**
 * The Search Recipes interactor: finds saved recipes whose name or ingredients match
 * the user's query. It depends only on interfaces, never on Swing or the file DAO.
 */
public class SearchRecipesInteractor implements SearchRecipesInputBoundary {

    private final SearchRecipesDataAccessInterface recipeDataAccessObject;
    private final SearchRecipesOutputBoundary searchRecipesPresenter;

    /**
     * Creates the interactor.
     *
     * @param recipeDataAccessObject where the saved recipes come from
     * @param searchRecipesPresenter where the results are sent
     */
    public SearchRecipesInteractor(SearchRecipesDataAccessInterface recipeDataAccessObject,
                                   SearchRecipesOutputBoundary searchRecipesPresenter) {
        this.recipeDataAccessObject = recipeDataAccessObject;
        this.searchRecipesPresenter = searchRecipesPresenter;
    }

    @Override
    public void execute(SearchRecipesInputData inputData) {
        final String query = inputData.getQuery().trim();
        if (query.isEmpty()) {
            searchRecipesPresenter.prepareFailView("Please enter a recipe name or ingredient.");
        }
        else {
            final RecipeCollection collection = new RecipeCollection(recipeDataAccessObject.getAllRecipes());
            final List<Recipe> matches = collection.search(query);
            if (matches.isEmpty()) {
                searchRecipesPresenter.prepareFailView("No recipes found for \"" + query + "\".");
            }
            else {
                searchRecipesPresenter.prepareSuccessView(
                        new SearchRecipesOutputData(query, RecipeSummary.fromRecipes(matches)));
            }
        }
    }
}
