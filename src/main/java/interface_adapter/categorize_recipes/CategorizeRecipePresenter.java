package interface_adapter.categorize_recipes;

import use_case.categorize_recipes.CategorizeRecipeOutputBoundary;
import use_case.categorize_recipes.CategorizeRecipeOutputData;

/** The Presenter for Categorize Recipes. */
public class CategorizeRecipePresenter implements CategorizeRecipeOutputBoundary {

    private final CategorizeRecipeViewModel categorizeRecipeViewModel;

    /**
     * Creates the presenter.
     *
     * @param categorizeRecipeViewModel the view model to update
     */
    public CategorizeRecipePresenter(CategorizeRecipeViewModel categorizeRecipeViewModel) {
        this.categorizeRecipeViewModel = categorizeRecipeViewModel;
    }

    @Override
    public void prepareSuccessView(CategorizeRecipeOutputData outputData) {
        final CategorizeRecipeState state = categorizeRecipeViewModel.getState();
        state.setRecipes(outputData.getRecipes());
        state.setMessage(outputData.getMessage());
        state.setErrorMessage("");
        categorizeRecipeViewModel.firePropertyChange();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final CategorizeRecipeState state = categorizeRecipeViewModel.getState();
        state.setMessage("");
        state.setErrorMessage(errorMessage);
        categorizeRecipeViewModel.firePropertyChange();
    }
}
