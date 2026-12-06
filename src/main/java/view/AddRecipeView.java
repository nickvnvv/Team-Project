package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import interface_adapter.add_recipe.AddRecipeController;
import interface_adapter.add_recipe.AddRecipeState;
import interface_adapter.add_recipe.AddRecipeViewModel;

/**
 * The view where the user types in a recipe of their own and saves it to their collection.
 */
public class AddRecipeView extends JPanel implements PropertyChangeListener {

    private static final int FIELD_COLUMNS = 30;
    private static final int SHORT_COLUMNS = 8;
    private static final int TEXT_ROWS = 6;
    private static final int TEXT_PADDING = 8;
    private static final int CARD_PADDING = 20;
    private static final int LABEL_GAP = 16;
    private static final int ROW_GAP = 6;

    private final JTextField nameField = Widgets.textField(FIELD_COLUMNS, "e.g. Lemon garlic pasta");
    private final JTextArea ingredientsArea = new JTextArea(TEXT_ROWS, FIELD_COLUMNS);
    private final JTextArea instructionsArea = new JTextArea(TEXT_ROWS, FIELD_COLUMNS);
    private final JTextField preparationTimeField = Widgets.textField(SHORT_COLUMNS, "e.g. 25");
    private final JTextField categoryField = Widgets.textField(FIELD_COLUMNS, "e.g. Dinner");
    private final MessageBanner messageBanner = new MessageBanner();

    private final transient AddRecipeViewModel addRecipeViewModel;
    private transient AddRecipeController addRecipeController;

    /**
     * Creates the view and registers it with its view model.
     *
     * @param addRecipeViewModel the view model this view displays
     */
    public AddRecipeView(AddRecipeViewModel addRecipeViewModel) {
        super(new BorderLayout(Theme.GAP, Theme.GAP));
        this.addRecipeViewModel = addRecipeViewModel;
        addRecipeViewModel.addPropertyChangeListener(this);
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(Theme.PADDING, Theme.PADDING, Theme.PADDING, Theme.PADDING));

        ingredientsArea.setToolTipText("One ingredient per line, for example \"2 cup flour\"");
        Widgets.styleText(ingredientsArea, "One ingredient per line, e.g. 2 cup flour");
        Widgets.styleText(instructionsArea, "Describe each step of the recipe");
        instructionsArea.setLineWrap(true);
        instructionsArea.setWrapStyleWord(true);

        final RoundedPanel form = new RoundedPanel(new GridBagLayout(), Theme.CARD, Theme.CARD_BORDER);
        form.setBorder(BorderFactory.createEmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));
        addRow(form, "Name:", nameField, 0);
        addRow(form, "Ingredients (one per line):", textScroller(ingredientsArea), 1);
        addRow(form, "Instructions:", textScroller(instructionsArea), 1);
        addRow(form, "Prep time (minutes):", preparationTimeField, 0);
        addRow(form, "Category (optional):", categoryField, 0);

        final JButton saveButton = Widgets.primaryButton("Save");
        saveButton.addActionListener(event -> save());
        final JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(saveButton);

        add(Widgets.header("Add Recipe", "Write down a recipe of your own and keep it in your collection",
                messageBanner), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    public void setAddRecipeController(AddRecipeController addRecipeController) {
        this.addRecipeController = addRecipeController;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final AddRecipeState state = addRecipeViewModel.getState();
        nameField.setText(state.getName());
        ingredientsArea.setText(state.getIngredientsText());
        instructionsArea.setText(state.getInstructions());
        preparationTimeField.setText(state.getPreparationTime());
        categoryField.setText(state.getCategory());
        if (state.getErrorMessage().isEmpty()) {
            messageBanner.showSuccess(state.getSuccessMessage());
        }
        else {
            messageBanner.showError(state.getErrorMessage());
        }
    }

    private void save() {
        final AddRecipeState state = addRecipeViewModel.getState();
        state.setName(nameField.getText());
        state.setIngredientsText(ingredientsArea.getText());
        state.setInstructions(instructionsArea.getText());
        state.setPreparationTime(preparationTimeField.getText());
        state.setCategory(categoryField.getText());
        addRecipeController.execute(state.getName(), state.getIngredientsText(), state.getInstructions(),
                state.getPreparationTime(), state.getCategory());
    }

    /**
     * Wraps a text area in a rounded, bordered scroll pane with some inner padding.
     *
     * @param area the text area
     * @return the scroll pane
     */
    private static JScrollPane textScroller(JTextArea area) {
        area.setBorder(BorderFactory.createEmptyBorder(TEXT_PADDING, TEXT_PADDING, TEXT_PADDING, TEXT_PADDING));
        final JScrollPane scroller = new JScrollPane(area);
        scroller.getViewport().setBackground(Theme.FIELD);
        return scroller;
    }

    /**
     * Adds a label and its field as the next row of the form.
     *
     * @param form the form panel, which holds one label and one field per row
     * @param label the label text
     * @param field the input component
     * @param weight how much of the form's spare height the row takes
     */
    private static void addRow(JPanel form, String label, JComponent field, double weight) {
        final int row = form.getComponentCount() / 2;
        final GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.NORTHWEST;
        labelConstraints.insets = new Insets(ROW_GAP + TEXT_PADDING, 0, ROW_GAP, LABEL_GAP);
        form.add(Widgets.label(label), labelConstraints);

        final GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.weighty = weight;
        fieldConstraints.fill = GridBagConstraints.BOTH;
        fieldConstraints.anchor = GridBagConstraints.NORTHWEST;
        fieldConstraints.insets = new Insets(ROW_GAP, 0, ROW_GAP, 0);
        form.add(field, fieldConstraints);
    }
}
