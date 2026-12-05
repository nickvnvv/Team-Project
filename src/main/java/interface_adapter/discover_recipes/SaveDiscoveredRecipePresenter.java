package interface_adapter.discover_recipes;

import use_case.discover_recipes.SaveDiscoveredRecipeOutputBoundary;
import use_case.discover_recipes.SaveDiscoveredRecipeOutputData;

/**
 * The Presenter for saving a discovered recipe. It reports the result on the Discover
 * Recipes view without clearing the current results.
 */
public class SaveDiscoveredRecipePresenter implements SaveDiscoveredRecipeOutputBoundary {

    private final DiscoverRecipesViewModel discoverRecipesViewModel;

    /**
     * Creates the presenter.
     *
     * @param discoverRecipesViewModel the view model to update
     */
    public SaveDiscoveredRecipePresenter(DiscoverRecipesViewModel discoverRecipesViewModel) {
        this.discoverRecipesViewModel = discoverRecipesViewModel;
    }

    @Override
    public void prepareSuccessView(SaveDiscoveredRecipeOutputData outputData) {
        final DiscoverRecipesState state = discoverRecipesViewModel.getState();
        state.setErrorMessage("");
        state.setStatusMessage("Saved \"" + outputData.getRecipeName() + "\" to your recipes.");
        discoverRecipesViewModel.firePropertyChange();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final DiscoverRecipesState state = discoverRecipesViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setStatusMessage("");
        discoverRecipesViewModel.firePropertyChange();
    }
}
