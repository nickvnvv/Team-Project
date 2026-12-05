package interface_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.Ingredient;
import entity.Recipe;
import interface_adapter.discover_recipes.DiscoverRecipesPresenter;
import interface_adapter.discover_recipes.DiscoverRecipesState;
import interface_adapter.discover_recipes.DiscoverRecipesViewModel;
import interface_adapter.discover_recipes.SaveDiscoveredRecipePresenter;
import interface_adapter.search_recipes.SearchRecipesPresenter;
import interface_adapter.search_recipes.SearchRecipesState;
import interface_adapter.search_recipes.SearchRecipesViewModel;
import use_case.RecipeSummary;
import use_case.discover_recipes.DiscoverRecipesOutputData;
import use_case.discover_recipes.SaveDiscoveredRecipeOutputData;
import use_case.search_recipes.SearchRecipesOutputData;

class PresenterTest {

    private final List<RecipeSummary> summaries = RecipeSummary.fromRecipes(List.of(
            new Recipe("mealdb-1", "Penne", List.of(new Ingredient("penne", 1, "pound")), "Boil.", 0, "", "TheMealDB"),
            new Recipe("r2", "Toast", List.of(), "Toast it.", 5, "Breakfast", "User")));

    @Test
    void formatterShowsDefaultsForMissingCategoryAndTime() {
        final String details = RecipeDetailsFormatter.format(summaries.get(0));

        assertTrue(details.contains("Category: Uncategorized"));
        assertTrue(details.contains("Prep time: Unknown"));
        assertTrue(details.contains("- 1 pound penne"));
        assertTrue(details.endsWith("Boil."));
        assertTrue(RecipeDetailsFormatter.format(summaries.get(1)).contains("Prep time: 5 min"));
    }

    @Test
    void searchPresenterFillsAndClearsState() {
        final SearchRecipesViewModel viewModel = new SearchRecipesViewModel();
        final int[] notifications = {0};
        viewModel.addPropertyChangeListener(event -> notifications[0]++);
        final SearchRecipesPresenter presenter = new SearchRecipesPresenter(viewModel);

        presenter.prepareSuccessView(new SearchRecipesOutputData("o", summaries));
        final SearchRecipesState state = viewModel.getState();
        assertEquals(List.of("Penne", "Toast"), state.getResultNames());
        assertEquals(2, state.getResultDetails().size());
        assertEquals("o", state.getQuery());
        assertEquals("", state.getErrorMessage());

        presenter.prepareFailView("No recipes found for \"x\".");
        assertTrue(state.getResultNames().isEmpty());
        assertEquals("No recipes found for \"x\".", state.getErrorMessage());
        assertEquals(2, notifications[0]);
    }

    @Test
    void discoverPresentersFillStateAndReportSaves() {
        final DiscoverRecipesViewModel viewModel = new DiscoverRecipesViewModel();
        final DiscoverRecipesPresenter presenter = new DiscoverRecipesPresenter(viewModel);
        final SaveDiscoveredRecipePresenter savePresenter = new SaveDiscoveredRecipePresenter(viewModel);
        final DiscoverRecipesState state = viewModel.getState();

        presenter.prepareSuccessView(new DiscoverRecipesOutputData("pen", summaries));
        assertEquals(List.of("mealdb-1", "r2"), state.getResultIds());
        assertEquals("pen", state.getKeyword());
        assertEquals("Found 2 recipe(s) on TheMealDB.", state.getStatusMessage());

        savePresenter.prepareSuccessView(new SaveDiscoveredRecipeOutputData("Penne"));
        assertEquals("Saved \"Penne\" to your recipes.", state.getStatusMessage());
        assertEquals(2, state.getResultNames().size());

        savePresenter.prepareFailView("Please select a recipe to save.");
        assertEquals("Please select a recipe to save.", state.getErrorMessage());
        assertEquals("", state.getStatusMessage());

        presenter.prepareFailView("No recipes found on TheMealDB for \"x\".");
        assertTrue(state.getResultIds().isEmpty());
        assertTrue(state.getResultDetails().isEmpty());
    }
}
