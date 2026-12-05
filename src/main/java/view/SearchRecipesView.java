package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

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

import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesState;
import interface_adapter.search_recipes.SearchRecipesViewModel;

/**
 * The view where the user searches their saved recipes by name or ingredient and reads
 * the details of a selected match.
 */
public class SearchRecipesView extends JPanel implements PropertyChangeListener {

    private static final int QUERY_COLUMNS = 25;
    private static final int LIST_WIDTH = 260;
    private static final int PADDING = 10;

    private final JTextField queryField = new JTextField(QUERY_COLUMNS);
    private final JLabel errorLabel = new JLabel(" ");
    private final DefaultListModel<String> resultsModel = new DefaultListModel<>();
    private final JList<String> resultsList = new JList<>(resultsModel);
    private final JTextArea detailsArea = new JTextArea();

    private final transient SearchRecipesViewModel searchRecipesViewModel;
    private transient SearchRecipesController searchRecipesController;

    /**
     * Creates the view and registers it with its view model.
     *
     * @param searchRecipesViewModel the view model this view displays
     */
    public SearchRecipesView(SearchRecipesViewModel searchRecipesViewModel) {
        super(new BorderLayout(PADDING, PADDING));
        this.searchRecipesViewModel = searchRecipesViewModel;
        searchRecipesViewModel.addPropertyChangeListener(this);
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        final JButton searchButton = new JButton("Search");
        searchButton.addActionListener(event -> search());
        queryField.addActionListener(event -> search());

        final JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Recipe name or ingredient:"));
        searchRow.add(queryField);
        searchRow.add(searchButton);
        errorLabel.setForeground(Color.RED);

        final JPanel header = new JPanel(new GridLayout(0, 1));
        header.add(new JLabel("Search My Recipes"));
        header.add(searchRow);
        header.add(errorLabel);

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

    public void setSearchRecipesController(SearchRecipesController searchRecipesController) {
        this.searchRecipesController = searchRecipesController;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final SearchRecipesState state = searchRecipesViewModel.getState();
        resultsModel.clear();
        for (String name : state.getResultNames()) {
            resultsModel.addElement(name);
        }
        detailsArea.setText("");
        errorLabel.setText(state.getErrorMessage() + " ");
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
            detailsArea.setText(searchRecipesViewModel.getState().getResultDetails().get(index));
            detailsArea.setCaretPosition(0);
        }
    }
}
