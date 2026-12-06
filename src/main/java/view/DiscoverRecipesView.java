package view;

import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import interface_adapter.discover_recipes.DiscoverRecipesController;
import interface_adapter.discover_recipes.DiscoverRecipesState;
import interface_adapter.discover_recipes.DiscoverRecipesViewModel;
import interface_adapter.discover_recipes.SaveDiscoveredRecipeController;

/**
 * The view where the user discovers recipes from TheMealDB, reads their details and saves
 * them into their own collection. Requests run on a background thread so the window stays
 * responsive; the view redraws on the Swing thread when its view model changes.
 */
public class DiscoverRecipesView extends JPanel implements PropertyChangeListener {

    private static final int KEYWORD_COLUMNS = 28;
    private static final int LIST_WIDTH = 380;

    private final JTextField keywordField = Widgets.textField(KEYWORD_COLUMNS, "e.g. chicken, curry, soup");
    private final JButton discoverButton = Widgets.primaryButton("Discover");
    private final JButton saveButton = Widgets.secondaryButton("Save to My Recipes");
    private final MessageBanner messageBanner = new MessageBanner();
    private final DefaultListModel<String> resultsModel = new DefaultListModel<>();
    private final HintList<String> resultsList = new HintList<>(resultsModel);
    private final RecipeDetailsPanel detailsPanel =
            new RecipeDetailsPanel("Select a recipe on the left to read it, then save it to your collection.");

    private final transient DiscoverRecipesViewModel discoverRecipesViewModel;
    private transient DiscoverRecipesController discoverRecipesController;
    private transient SaveDiscoveredRecipeController saveDiscoveredRecipeController;

    /**
     * Creates the view and registers it with its view model.
     *
     * @param discoverRecipesViewModel the view model this view displays
     */
    public DiscoverRecipesView(DiscoverRecipesViewModel discoverRecipesViewModel) {
        super(new BorderLayout(Theme.GAP, Theme.GAP));
        this.discoverRecipesViewModel = discoverRecipesViewModel;
        discoverRecipesViewModel.addPropertyChangeListener(this);
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(Theme.PADDING, Theme.PADDING, Theme.PADDING, Theme.PADDING));

        discoverButton.addActionListener(event -> discover());
        keywordField.addActionListener(event -> discover());
        saveButton.addActionListener(event -> saveSelected());

        resultsList.setEmptyHint("Type a meal name or keyword and press Discover");
        resultsList.getAccessibleContext().setAccessibleName("Discovered recipes");
        resultsList.setCellRenderer(new RecipeCellRenderer<>(name -> name, this::describeResult));
        resultsList.addListSelectionListener(event -> showSelectedDetails());

        add(Widgets.header("Discover New Recipes (TheMealDB)",
                "Browse meals from TheMealDB and save the ones you like to your collection",
                Widgets.row(Widgets.label("Meal name or keyword:"), keywordField, discoverButton, saveButton),
                messageBanner), BorderLayout.NORTH);
        add(Widgets.splitPane(Widgets.listScroller(resultsList), detailsPanel, LIST_WIDTH), BorderLayout.CENTER);
    }

    public void setDiscoverRecipesController(DiscoverRecipesController discoverRecipesController) {
        this.discoverRecipesController = discoverRecipesController;
    }

    public void setSaveDiscoveredRecipeController(SaveDiscoveredRecipeController saveDiscoveredRecipeController) {
        this.saveDiscoveredRecipeController = saveDiscoveredRecipeController;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        SwingUtilities.invokeLater(this::refresh);
    }

    private void refresh() {
        final DiscoverRecipesState state = discoverRecipesViewModel.getState();
        resultsList.setEmptyHint("");
        if (!state.getResultNames().equals(Collections.list(resultsModel.elements()))) {
            resultsModel.clear();
            for (String name : state.getResultNames()) {
                resultsModel.addElement(name);
            }
            detailsPanel.clear();
            if (!resultsModel.isEmpty()) {
                resultsList.setSelectedIndex(0);
            }
        }
        if (state.getErrorMessage().isEmpty()) {
            messageBanner.showSuccess(state.getStatusMessage());
        }
        else {
            messageBanner.showError(state.getErrorMessage());
        }
        setBusy(false);
    }

    private void discover() {
        final String keyword = keywordField.getText();
        runInBackground(() -> discoverRecipesController.execute(keyword));
    }

    private void saveSelected() {
        String recipeId = "";
        final int index = resultsList.getSelectedIndex();
        if (index >= 0) {
            recipeId = discoverRecipesViewModel.getState().getResultIds().get(index);
        }
        final String selectedId = recipeId;
        runInBackground(() -> saveDiscoveredRecipeController.execute(selectedId));
    }

    private void runInBackground(Runnable request) {
        setBusy(true);
        messageBanner.showInfo("Contacting TheMealDB...");
        new Thread(request, "themealdb-request").start();
    }

    private void setBusy(boolean busy) {
        discoverButton.setEnabled(!busy);
        saveButton.setEnabled(!busy);
    }

    private void showSelectedDetails() {
        final int index = resultsList.getSelectedIndex();
        if (index >= 0) {
            detailsPanel.showDetails(discoverRecipesViewModel.getState().getResultDetails().get(index));
        }
    }

    private String describeResult(int index) {
        final List<String> details = discoverRecipesViewModel.getState().getResultDetails();
        String description = "";
        if (index < details.size()) {
            description = RecipeDetails.parse(details.get(index)).describe();
        }
        return description;
    }
}
