package interface_adapter.discover_recipes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import interface_adapter.RecipeDetailsFormatter;
import use_case.RecipeSummary;
import use_case.discover_recipes.DiscoverRecipesOutputBoundary;
import use_case.discover_recipes.DiscoverRecipesOutputData;

/**
 * The Presenter for the Discover Recipes use case.
 */
public class DiscoverRecipesPresenter implements DiscoverRecipesOutputBoundary {

    private final DiscoverRecipesViewModel discoverRecipesViewModel;

    /**
     * Creates the presenter.
     *
     * @param discoverRecipesViewModel the view model to update
     */
    public DiscoverRecipesPresenter(DiscoverRecipesViewModel discoverRecipesViewModel) {
        this.discoverRecipesViewModel = discoverRecipesViewModel;
    }

    @Override
    public void prepareSuccessView(DiscoverRecipesOutputData outputData) {
        final List<String> ids = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        final List<String> details = new ArrayList<>();
        for (RecipeSummary summary : outputData.getResults()) {
            ids.add(summary.getRecipeId());
            names.add(summary.getName());
            details.add(RecipeDetailsFormatter.format(summary));
        }

        final DiscoverRecipesState state = discoverRecipesViewModel.getState();
        state.setKeyword(outputData.getKeyword());
        state.setResultIds(ids);
        state.setResultNames(names);
        state.setResultDetails(details);
        state.setErrorMessage("");
        state.setStatusMessage("Found " + ids.size() + " recipe(s) on TheMealDB.");
        discoverRecipesViewModel.firePropertyChange();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final DiscoverRecipesState state = discoverRecipesViewModel.getState();
        state.setResultIds(Collections.emptyList());
        state.setResultNames(Collections.emptyList());
        state.setResultDetails(Collections.emptyList());
        state.setErrorMessage(errorMessage);
        state.setStatusMessage("");
        discoverRecipesViewModel.firePropertyChange();
    }
}
