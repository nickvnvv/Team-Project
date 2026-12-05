package interface_adapter.search_recipes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import interface_adapter.RecipeDetailsFormatter;
import use_case.RecipeSummary;
import use_case.search_recipes.SearchRecipesOutputBoundary;
import use_case.search_recipes.SearchRecipesOutputData;

/**
 * The Presenter for the Search Recipes use case: turns the use case output into
 * display-ready text in the view model.
 */
public class SearchRecipesPresenter implements SearchRecipesOutputBoundary {

    private final SearchRecipesViewModel searchRecipesViewModel;

    /**
     * Creates the presenter.
     *
     * @param searchRecipesViewModel the view model to update
     */
    public SearchRecipesPresenter(SearchRecipesViewModel searchRecipesViewModel) {
        this.searchRecipesViewModel = searchRecipesViewModel;
    }

    @Override
    public void prepareSuccessView(SearchRecipesOutputData outputData) {
        final List<String> names = new ArrayList<>();
        final List<String> details = new ArrayList<>();
        for (RecipeSummary summary : outputData.getResults()) {
            names.add(summary.getName());
            details.add(RecipeDetailsFormatter.format(summary));
        }

        final SearchRecipesState state = searchRecipesViewModel.getState();
        state.setQuery(outputData.getQuery());
        state.setResultNames(names);
        state.setResultDetails(details);
        state.setErrorMessage("");
        searchRecipesViewModel.firePropertyChange();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final SearchRecipesState state = searchRecipesViewModel.getState();
        state.setResultNames(Collections.emptyList());
        state.setResultDetails(Collections.emptyList());
        state.setErrorMessage(errorMessage);
        searchRecipesViewModel.firePropertyChange();
    }
}
