package view;

import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesState;
import interface_adapter.search_recipes.SearchRecipesViewModel;

/**
 * The view where the user searches their saved recipes by name or ingredient and reads
 * the details of a selected match.
 */
public class SearchRecipesView extends JPanel implements PropertyChangeListener {

    private static final int QUERY_COLUMNS = 28;
    private static final int LIST_WIDTH = 380;

    private final JTextField queryField = Widgets.textField(QUERY_COLUMNS, "e.g. feta, pasta, pancakes");
    private final MessageBanner messageBanner = new MessageBanner();
    private final DefaultListModel<String> resultsModel = new DefaultListModel<>();
    private final HintList<String> resultsList = new HintList<>(resultsModel);
    private final RecipeDetailsPanel detailsPanel =
            new RecipeDetailsPanel("Select a recipe on the left to see its ingredients and instructions.");

    private final transient SearchRecipesViewModel searchRecipesViewModel;
    private transient SearchRecipesController searchRecipesController;

    /**
     * Creates the view and registers it with its view model.
     *
     * @param searchRecipesViewModel the view model this view displays
     */
    public SearchRecipesView(SearchRecipesViewModel searchRecipesViewModel) {
        super(new BorderLayout(Theme.GAP, Theme.GAP));
        this.searchRecipesViewModel = searchRecipesViewModel;
        searchRecipesViewModel.addPropertyChangeListener(this);
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(Theme.PADDING, Theme.PADDING, Theme.PADDING, Theme.PADDING));

        final JButton searchButton = Widgets.primaryButton("Search");
        searchButton.addActionListener(event -> search());
        queryField.addActionListener(event -> search());

        resultsList.setEmptyHint("Type a recipe name or ingredient and press Search");
        resultsList.getAccessibleContext().setAccessibleName("Matching recipes");
        resultsList.setCellRenderer(new RecipeCellRenderer<>(name -> name, this::describeResult));
        resultsList.addListSelectionListener(event -> showSelectedDetails());

        add(Widgets.header("Search My Recipes", "Find your saved recipes by name or ingredient",
                Widgets.row(Widgets.label("Recipe name or ingredient:"), queryField, searchButton),
                messageBanner), BorderLayout.NORTH);
        add(Widgets.splitPane(Widgets.listScroller(resultsList), detailsPanel, LIST_WIDTH), BorderLayout.CENTER);
    }

    public void setSearchRecipesController(SearchRecipesController searchRecipesController) {
        this.searchRecipesController = searchRecipesController;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final SearchRecipesState state = searchRecipesViewModel.getState();
        resultsList.setEmptyHint("");
        resultsModel.clear();
        for (String name : state.getResultNames()) {
            resultsModel.addElement(name);
        }
        detailsPanel.clear();
        messageBanner.showError(state.getErrorMessage());
        if (!resultsModel.isEmpty()) {
            resultsList.setSelectedIndex(0);
        }
    }

    private void search() {
        searchRecipesController.execute(queryField.getText());
    }

    private void showSelectedDetails() {
        final int index = resultsList.getSelectedIndex();
        if (index >= 0) {
            detailsPanel.showDetails(searchRecipesViewModel.getState().getResultDetails().get(index));
        }
    }

    private String describeResult(int index) {
        final List<String> details = searchRecipesViewModel.getState().getResultDetails();
        String description = "";
        if (index < details.size()) {
            description = RecipeDetails.parse(details.get(index)).describe();
        }
        return description;
    }
}
