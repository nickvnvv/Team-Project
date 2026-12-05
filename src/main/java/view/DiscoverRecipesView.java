package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Collections;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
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

    private static final int KEYWORD_COLUMNS = 25;
    private static final int LIST_WIDTH = 260;
    private static final int PADDING = 10;
    private static final Color STATUS_COLOR = new Color(0, 110, 0);

    private final JTextField keywordField = new JTextField(KEYWORD_COLUMNS);
    private final JButton discoverButton = new JButton("Discover");
    private final JButton saveButton = new JButton("Save to My Recipes");
    private final JLabel messageLabel = new JLabel(" ");
    private final DefaultListModel<String> resultsModel = new DefaultListModel<>();
    private final JList<String> resultsList = new JList<>(resultsModel);
    private final JTextArea detailsArea = new JTextArea();

    private final transient DiscoverRecipesViewModel discoverRecipesViewModel;
    private transient DiscoverRecipesController discoverRecipesController;
    private transient SaveDiscoveredRecipeController saveDiscoveredRecipeController;

    /**
     * Creates the view and registers it with its view model.
     *
     * @param discoverRecipesViewModel the view model this view displays
     */
    public DiscoverRecipesView(DiscoverRecipesViewModel discoverRecipesViewModel) {
        super(new BorderLayout(PADDING, PADDING));
        this.discoverRecipesViewModel = discoverRecipesViewModel;
        discoverRecipesViewModel.addPropertyChangeListener(this);
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        discoverButton.addActionListener(event -> discover());
        keywordField.addActionListener(event -> discover());
        saveButton.addActionListener(event -> saveSelected());

        final JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Meal name or keyword:"));
        searchRow.add(keywordField);
        searchRow.add(discoverButton);
        searchRow.add(saveButton);

        final JPanel header = new JPanel(new GridLayout(0, 1));
        header.add(new JLabel("Discover New Recipes (TheMealDB)"));
        header.add(searchRow);
        header.add(messageLabel);

        resultsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsList.addListSelectionListener(event -> showSelectedDetails());
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);

        final JSplitPane body = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(resultsList), new JScrollPane(detailsArea));
        body.setDividerLocation(LIST_WIDTH);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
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
        if (!state.getResultNames().equals(Collections.list(resultsModel.elements()))) {
            resultsModel.clear();
            for (String name : state.getResultNames()) {
                resultsModel.addElement(name);
            }
            detailsArea.setText("");
            if (!resultsModel.isEmpty()) {
                resultsList.setSelectedIndex(0);
            }
        }
        if (state.getErrorMessage().isEmpty()) {
            showMessage(state.getStatusMessage(), STATUS_COLOR);
        }
        else {
            showMessage(state.getErrorMessage(), Color.RED);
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
        showMessage("Contacting TheMealDB...", Color.DARK_GRAY);
        new Thread(request, "themealdb-request").start();
    }

    private void setBusy(boolean busy) {
        discoverButton.setEnabled(!busy);
        saveButton.setEnabled(!busy);
    }

    private void showMessage(String message, Color color) {
        messageLabel.setForeground(color);
        messageLabel.setText(message + " ");
    }

    private void showSelectedDetails() {
        final int index = resultsList.getSelectedIndex();
        if (index >= 0) {
            detailsArea.setText(discoverRecipesViewModel.getState().getResultDetails().get(index));
            detailsArea.setCaretPosition(0);
        }
    }
}
