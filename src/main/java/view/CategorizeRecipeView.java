package view;

import java.awt.BorderLayout;
import java.awt.event.HierarchyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListModel;

import interface_adapter.categorize_recipes.CategorizeRecipeController;
import interface_adapter.categorize_recipes.CategorizeRecipeState;
import interface_adapter.categorize_recipes.CategorizeRecipeViewModel;
import use_case.RecipeSummary;

/** Shows saved recipes and lets the user update and filter their categories. */
public class CategorizeRecipeView extends JPanel implements PropertyChangeListener {

    private static final int FIELD_COLUMNS = 20;
    private static final int CARD_PADDING = 16;

    private final JTextField filterField = Widgets.textField(FIELD_COLUMNS, "e.g. Dessert");
    private final JTextField categoryField = Widgets.textField(FIELD_COLUMNS, "e.g. Breakfast");
    private final HintList<RecipeSummary> recipesList = new HintList<>(new DefaultListModel<>());
    private final MessageBanner messageBanner = new MessageBanner();
    private final transient CategorizeRecipeViewModel categorizeRecipeViewModel;
    private transient CategorizeRecipeController categorizeRecipeController;
    private String activeFilter = "";

    /**
     * Creates the panel and registers it with its view model.
     *
     * @param categorizeRecipeViewModel the view model this view displays
     */
    public CategorizeRecipeView(CategorizeRecipeViewModel categorizeRecipeViewModel) {
        super(new BorderLayout(Theme.GAP, Theme.GAP));
        this.categorizeRecipeViewModel = categorizeRecipeViewModel;
        categorizeRecipeViewModel.addPropertyChangeListener(this);
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(Theme.PADDING, Theme.PADDING, Theme.PADDING, Theme.PADDING));

        configureRecipeList();
        add(Widgets.header("Categorize Recipes", "Sort your saved recipes into categories and filter them by category",
                createFilterRow(), messageBanner), BorderLayout.NORTH);
        add(Widgets.listScroller(recipesList), BorderLayout.CENTER);
        add(createCategoryCard(), BorderLayout.SOUTH);

        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()
                    && categorizeRecipeController != null) {
                refresh();
            }
        });
    }

    public void setCategorizeRecipeController(CategorizeRecipeController categorizeRecipeController) {
        this.categorizeRecipeController = categorizeRecipeController;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        final CategorizeRecipeState state = categorizeRecipeViewModel.getState();
        if (state.getErrorMessage().isEmpty()) {
            showRecipes(state.getRecipes());
            messageBanner.showSuccess(state.getMessage());
        }
        else {
            messageBanner.showError(state.getErrorMessage());
        }
    }

    private JPanel createFilterRow() {
        final JButton filterButton = Widgets.secondaryButton("Filter");
        filterButton.addActionListener(event -> applyFilter());
        filterField.addActionListener(event -> applyFilter());
        final JButton refreshButton = Widgets.secondaryButton("Refresh");
        refreshButton.addActionListener(event -> refresh());

        final JLabel filterLabel = Widgets.label("Category filter (blank shows all)");
        filterLabel.setLabelFor(filterField);
        return Widgets.row(filterLabel, filterField, filterButton, refreshButton);
    }

    private JPanel createCategoryCard() {
        final JButton updateButton = Widgets.primaryButton("Update Category");
        updateButton.addActionListener(event -> updateCategory());
        categoryField.addActionListener(event -> updateCategory());

        final JLabel categoryLabel = Widgets.label("Category");
        categoryLabel.setLabelFor(categoryField);
        final JPanel row = Widgets.row(categoryLabel, categoryField, updateButton);
        row.setBorder(BorderFactory.createEmptyBorder());

        final RoundedPanel card = new RoundedPanel(new BorderLayout(), Theme.CARD, Theme.CARD_BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));
        card.add(row, BorderLayout.CENTER);
        return card;
    }

    private void configureRecipeList() {
        recipesList.getAccessibleContext().setAccessibleName("Saved recipes");
        recipesList.setEmptyHint("Your saved recipes will appear here");
        recipesList.setCellRenderer(new RecipeCellRenderer<>(RecipeSummary::getName, this::describeRecipe));
        recipesList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                final RecipeSummary selectedRecipe = recipesList.getSelectedValue();
                String category = "";
                if (selectedRecipe != null) {
                    category = selectedRecipe.getCategory();
                }
                categoryField.setText(category);
            }
        });
    }

    private void showRecipes(List<RecipeSummary> recipes) {
        final String selectedId = selectedRecipeId();
        recipesList.setListData(recipes.toArray(new RecipeSummary[0]));
        for (int index = 0; index < recipes.size(); index++) {
            if (recipes.get(index).getRecipeId().equals(selectedId)) {
                recipesList.setSelectedIndex(index);
            }
        }
        if (activeFilter.isEmpty()) {
            recipesList.setEmptyHint("Your saved recipes will appear here");
        }
        else {
            recipesList.setEmptyHint("No saved recipes in this category");
        }
    }

    private String describeRecipe(int index) {
        final ListModel<RecipeSummary> recipes = recipesList.getModel();
        String description = "";
        if (index < recipes.getSize()) {
            final RecipeSummary recipe = recipes.getElementAt(index);
            description = RecipeDetails.describe(recipe.getCategory(), recipe.getIngredientLines().size());
        }
        return description;
    }

    private String selectedRecipeId() {
        final RecipeSummary recipe = recipesList.getSelectedValue();
        String recipeId = null;
        if (recipe != null) {
            recipeId = recipe.getRecipeId();
        }
        return recipeId;
    }

    private void applyFilter() {
        activeFilter = filterField.getText().strip();
        filterField.setText(activeFilter);
        refresh();
    }

    private void refresh() {
        categorizeRecipeController.filterByCategory(activeFilter);
    }

    private void updateCategory() {
        categorizeRecipeController.execute(selectedRecipeId(), categoryField.getText(), activeFilter);
    }
}
