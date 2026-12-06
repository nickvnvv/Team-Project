package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.HierarchyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import interface_adapter.categorize_recipes.CategorizeRecipeController;
import interface_adapter.categorize_recipes.CategorizeRecipeState;
import interface_adapter.categorize_recipes.CategorizeRecipeViewModel;
import use_case.RecipeSummary;

/** Shows saved recipes and lets the user update and filter their categories. */
public class CategorizeRecipeView extends JPanel implements PropertyChangeListener {

    private static final int FIELD_COLUMNS = 20;
    private static final int PADDING = 10;

    private final JTextField filterField = new JTextField(FIELD_COLUMNS);
    private final JTextField categoryField = new JTextField(FIELD_COLUMNS);
    private final JList<RecipeSummary> recipesList = new JList<>();
    private final JLabel messageLabel = new JLabel(" ");
    private final transient CategorizeRecipeViewModel categorizeRecipeViewModel;
    private transient CategorizeRecipeController categorizeRecipeController;
    private String activeFilter = "";

    /**
     * Creates the panel and registers it with its view model.
     *
     * @param categorizeRecipeViewModel the view model this view displays
     */
    public CategorizeRecipeView(CategorizeRecipeViewModel categorizeRecipeViewModel) {
        super(new BorderLayout(PADDING, PADDING));
        this.categorizeRecipeViewModel = categorizeRecipeViewModel;
        categorizeRecipeViewModel.addPropertyChangeListener(this);
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        messageLabel.putClientProperty("html.disable", Boolean.TRUE);

        configureRecipeList();
        add(createFilterRow(), BorderLayout.NORTH);
        add(new JScrollPane(recipesList), BorderLayout.CENTER);

        final JPanel footer = new JPanel(new BorderLayout());
        footer.add(createCategoryRow(), BorderLayout.NORTH);
        footer.add(messageLabel, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);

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
            messageLabel.setForeground(getForeground());
            messageLabel.setText(state.getMessage());
        }
        else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getErrorMessage());
        }
    }

    private JPanel createFilterRow() {
        final JButton filterButton = new JButton("Filter");
        filterButton.addActionListener(event -> applyFilter());
        filterField.addActionListener(event -> applyFilter());
        final JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(event -> refresh());

        final JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        final JLabel filterLabel = new JLabel("Category filter (blank shows all)");
        filterLabel.setLabelFor(filterField);
        row.add(filterLabel);
        row.add(filterField);
        row.add(filterButton);
        row.add(refreshButton);
        return row;
    }

    private JPanel createCategoryRow() {
        final JButton updateButton = new JButton("Update Category");
        updateButton.addActionListener(event -> updateCategory());
        categoryField.addActionListener(event -> updateCategory());

        final JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        final JLabel categoryLabel = new JLabel("Category");
        categoryLabel.setLabelFor(categoryField);
        row.add(categoryLabel);
        row.add(categoryField);
        row.add(updateButton);
        return row;
    }

    private void configureRecipeList() {
        recipesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        recipesList.getAccessibleContext().setAccessibleName("Saved recipes");
        final DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        renderer.putClientProperty("html.disable", Boolean.TRUE);
        recipesList.setCellRenderer((list, recipe, index, selected, focused) -> {
            String category = recipe.getCategory();
            if (category.isBlank()) {
                category = "Uncategorized";
            }
            final String label = recipe.getName() + " (" + category + ")";
            return renderer.getListCellRendererComponent(list, label, index, selected, focused);
        });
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
