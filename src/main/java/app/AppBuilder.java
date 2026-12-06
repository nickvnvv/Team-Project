package app;

import java.awt.BorderLayout;
import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import data_access.FileRecipeDataAccessObject;
import data_access.MealDbRecipeDataAccessObject;
import entity.RecipeFactory;
import interface_adapter.NavigationController;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_recipe.AddRecipeController;
import interface_adapter.add_recipe.AddRecipePresenter;
import interface_adapter.add_recipe.AddRecipeViewModel;
import interface_adapter.categorize_recipes.CategorizeRecipeController;
import interface_adapter.categorize_recipes.CategorizeRecipePresenter;
import interface_adapter.categorize_recipes.CategorizeRecipeViewModel;
import interface_adapter.discover_recipes.DiscoverRecipesController;
import interface_adapter.discover_recipes.DiscoverRecipesPresenter;
import interface_adapter.discover_recipes.DiscoverRecipesViewModel;
import interface_adapter.discover_recipes.SaveDiscoveredRecipeController;
import interface_adapter.discover_recipes.SaveDiscoveredRecipePresenter;
import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesPresenter;
import interface_adapter.search_recipes.SearchRecipesViewModel;
import use_case.add_recipe.AddRecipeInputBoundary;
import use_case.add_recipe.AddRecipeInteractor;
import use_case.add_recipe.AddRecipeOutputBoundary;
import use_case.categorize_recipes.CategorizeRecipeInputBoundary;
import use_case.categorize_recipes.CategorizeRecipeInteractor;
import use_case.categorize_recipes.CategorizeRecipeOutputBoundary;
import use_case.discover_recipes.DiscoverRecipesInputBoundary;
import use_case.discover_recipes.DiscoverRecipesInteractor;
import use_case.discover_recipes.DiscoverRecipesOutputBoundary;
import use_case.discover_recipes.SaveDiscoveredRecipeInputBoundary;
import use_case.discover_recipes.SaveDiscoveredRecipeInteractor;
import use_case.discover_recipes.SaveDiscoveredRecipeOutputBoundary;
import use_case.search_recipes.SearchRecipesInputBoundary;
import use_case.search_recipes.SearchRecipesInteractor;
import use_case.search_recipes.SearchRecipesOutputBoundary;
import view.AddRecipeView;
import view.CategorizeRecipeView;
import view.DiscoverRecipesView;
import view.NavigationBar;
import view.SearchRecipesView;
import view.ViewManager;

/**
 * Builds the application one view and one use case at a time (Builder pattern).
 * This is the only class that knows about every layer; it creates each object and
 * injects its dependencies.
 *
 * <p>To add a use case, add one {@code addXView()} method that creates the view model and
 * view and calls {@link #addView}, and one {@code addXUseCase()} method that wires the
 * presenter, interactor and controller. Then call both from {@link Main}.
 */
// -@cs[ClassDataAbstractionCoupling|ClassFanOutComplexity] Composition root, it must create every object.
public class AppBuilder {

    /** The file the user's recipe collection is stored in. */
    public static final String RECIPES_FILE = "recipes.json";

    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final NavigationBar navigationBar = new NavigationBar(new NavigationController(viewManagerModel));

    private final RecipeFactory recipeFactory = new RecipeFactory();
    private final FileRecipeDataAccessObject recipeDataAccessObject =
            new FileRecipeDataAccessObject(RECIPES_FILE, recipeFactory);
    private final MealDbRecipeDataAccessObject mealDbDataAccessObject = new MealDbRecipeDataAccessObject(recipeFactory);

    private final ViewManager viewManager;
    private String initialViewName = "";

    private SearchRecipesViewModel searchRecipesViewModel;
    private SearchRecipesView searchRecipesView;
    private DiscoverRecipesViewModel discoverRecipesViewModel;
    private DiscoverRecipesView discoverRecipesView;
    private AddRecipeViewModel addRecipeViewModel;
    private AddRecipeView addRecipeView;
    private CategorizeRecipeViewModel categorizeRecipeViewModel;
    private CategorizeRecipeView categorizeRecipeView;

    /**
     * Creates an application builder with no views.
     */
    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);
        viewManagerModel.addPropertyChangeListener(navigationBar);
    }

    /**
     * Adds the Search Recipes view.
     *
     * @return this builder
     */
    public AppBuilder addSearchRecipesView() {
        searchRecipesViewModel = new SearchRecipesViewModel();
        searchRecipesView = new SearchRecipesView(searchRecipesViewModel);
        addView(searchRecipesView, searchRecipesViewModel.getViewName(), "Search My Recipes");
        return this;
    }

    /**
     * Adds the Search Recipes use case. Call {@link #addSearchRecipesView()} first.
     *
     * @return this builder
     */
    public AppBuilder addSearchRecipesUseCase() {
        final SearchRecipesOutputBoundary searchRecipesPresenter = new SearchRecipesPresenter(searchRecipesViewModel);
        final SearchRecipesInputBoundary searchRecipesInteractor =
                new SearchRecipesInteractor(recipeDataAccessObject, searchRecipesPresenter);
        searchRecipesView.setSearchRecipesController(new SearchRecipesController(searchRecipesInteractor));
        return this;
    }

    /**
     * Adds the Discover Recipes view.
     *
     * @return this builder
     */
    public AppBuilder addDiscoverRecipesView() {
        discoverRecipesViewModel = new DiscoverRecipesViewModel();
        discoverRecipesView = new DiscoverRecipesView(discoverRecipesViewModel);
        addView(discoverRecipesView, discoverRecipesViewModel.getViewName(), "Discover Recipes");
        return this;
    }

    /**
     * Adds the Discover Recipes use case, including saving a discovered recipe into the
     * user's collection. Call {@link #addDiscoverRecipesView()} first.
     *
     * @return this builder
     */
    public AppBuilder addDiscoverRecipesUseCase() {
        final DiscoverRecipesOutputBoundary discoverRecipesPresenter =
                new DiscoverRecipesPresenter(discoverRecipesViewModel);
        final DiscoverRecipesInputBoundary discoverRecipesInteractor =
                new DiscoverRecipesInteractor(mealDbDataAccessObject, discoverRecipesPresenter);
        discoverRecipesView.setDiscoverRecipesController(new DiscoverRecipesController(discoverRecipesInteractor));

        final SaveDiscoveredRecipeOutputBoundary saveDiscoveredRecipePresenter =
                new SaveDiscoveredRecipePresenter(discoverRecipesViewModel);
        final SaveDiscoveredRecipeInputBoundary saveDiscoveredRecipeInteractor = new SaveDiscoveredRecipeInteractor(
                mealDbDataAccessObject, recipeDataAccessObject, saveDiscoveredRecipePresenter);
        discoverRecipesView.setSaveDiscoveredRecipeController(
                new SaveDiscoveredRecipeController(saveDiscoveredRecipeInteractor));
        return this;
    }

    /**
     * Adds the Add Recipe view.
     *
     * @return this builder
     */
    public AppBuilder addAddRecipeView() {
        addRecipeViewModel = new AddRecipeViewModel();
        addRecipeView = new AddRecipeView(addRecipeViewModel);
        addView(addRecipeView, addRecipeViewModel.getViewName(), "Add Recipe");
        return this;
    }

    /**
     * Adds the Add Recipe use case. Call {@link #addAddRecipeView()} first.
     *
     * @return this builder
     */
    public AppBuilder addAddRecipeUseCase() {
        final AddRecipeOutputBoundary addRecipePresenter = new AddRecipePresenter(addRecipeViewModel);
        final AddRecipeInputBoundary addRecipeInteractor =
                new AddRecipeInteractor(recipeDataAccessObject, addRecipePresenter, recipeFactory);
        addRecipeView.setAddRecipeController(new AddRecipeController(addRecipeInteractor));
        return this;
    }

    /**
     * Adds the Categorize Recipes view.
     *
     * @return this builder
     */
    public AppBuilder addCategorizeRecipeView() {
        categorizeRecipeViewModel = new CategorizeRecipeViewModel();
        categorizeRecipeView = new CategorizeRecipeView(categorizeRecipeViewModel);
        addView(categorizeRecipeView, categorizeRecipeViewModel.getViewName(), "Categorize Recipes");
        return this;
    }

    /**
     * Adds the Categorize Recipes use case. Call {@link #addCategorizeRecipeView()} first.
     *
     * @return this builder
     */
    public AppBuilder addCategorizeRecipeUseCase() {
        final CategorizeRecipeOutputBoundary categorizeRecipePresenter =
                new CategorizeRecipePresenter(categorizeRecipeViewModel);
        final CategorizeRecipeInputBoundary categorizeRecipeInteractor =
                new CategorizeRecipeInteractor(recipeDataAccessObject, categorizeRecipePresenter, recipeFactory);
        categorizeRecipeView.setCategorizeRecipeController(new CategorizeRecipeController(categorizeRecipeInteractor));
        return this;
    }

    /**
     * Builds the application window. The first view added is shown first.
     *
     * @return the application window
     */
    public JFrame build() {
        final JFrame application = new JFrame("Recipe Organizer");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(navigationBar, BorderLayout.NORTH);
        application.add(cardPanel, BorderLayout.CENTER);

        viewManagerModel.setState(initialViewName);
        viewManagerModel.firePropertyChange();

        return application;
    }

    /**
     * Registers a view with the card layout and adds a navigation button for it.
     *
     * @param view the view panel
     * @param viewName the view's name, from its view model
     * @param navigationLabel the text of its navigation button
     */
    private void addView(JPanel view, String viewName, String navigationLabel) {
        cardPanel.add(view, viewName);
        navigationBar.addDestination(navigationLabel, viewName);
        if (initialViewName.isEmpty()) {
            initialViewName = viewName;
        }
    }
}
