package interface_adapter.add_recipe;

import use_case.add_recipe.AddRecipeOutputBoundary;
import use_case.add_recipe.AddRecipeOutputData;

/**
 * The Presenter for the Add Recipe use case: shows a confirmation and empties the form
 * after a save, or shows the error and keeps what the user typed.
 */
public class AddRecipePresenter implements AddRecipeOutputBoundary {

    private final AddRecipeViewModel addRecipeViewModel;

    /**
     * Creates the presenter.
     *
     * @param addRecipeViewModel the view model to update
     */
    public AddRecipePresenter(AddRecipeViewModel addRecipeViewModel) {
        this.addRecipeViewModel = addRecipeViewModel;
    }

    @Override
    public void prepareSuccessView(AddRecipeOutputData outputData) {
        String ingredientWord = "ingredients";
        if (outputData.getIngredientCount() == 1) {
            ingredientWord = "ingredient";
        }
        final AddRecipeState state = addRecipeViewModel.getState();
        state.clearForm();
        state.setErrorMessage("");
        state.setSuccessMessage("Saved \"" + outputData.getRecipeName() + "\" with "
                + outputData.getIngredientCount() + " " + ingredientWord + " to your recipes.");
        addRecipeViewModel.firePropertyChange();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final AddRecipeState state = addRecipeViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage("");
        addRecipeViewModel.firePropertyChange();
    }
}
