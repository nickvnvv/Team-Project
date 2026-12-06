package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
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
    private static final int SHORT_COLUMNS = 6;
    private static final int TEXT_ROWS = 6;
    private static final int PADDING = 10;
    private static final int GAP = 4;
    private static final Color SUCCESS_COLOR = new Color(0, 110, 0);

    private final JTextField nameField = new JTextField(FIELD_COLUMNS);
    private final JTextArea ingredientsArea = new JTextArea(TEXT_ROWS, FIELD_COLUMNS);
    private final JTextArea instructionsArea = new JTextArea(TEXT_ROWS, FIELD_COLUMNS);
    private final JTextField preparationTimeField = new JTextField(SHORT_COLUMNS);
    private final JTextField categoryField = new JTextField(FIELD_COLUMNS);
    private final JLabel messageLabel = new JLabel(" ");

    private final transient AddRecipeViewModel addRecipeViewModel;
    private transient AddRecipeController addRecipeController;

    /**
     * Creates the view and registers it with its view model.
     *
     * @param addRecipeViewModel the view model this view displays
     */
    public AddRecipeView(AddRecipeViewModel addRecipeViewModel) {
        super(new BorderLayout(PADDING, PADDING));
        this.addRecipeViewModel = addRecipeViewModel;
        addRecipeViewModel.addPropertyChangeListener(this);
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        ingredientsArea.setToolTipText("One ingredient per line, for example \"2 cup flour\"");
        instructionsArea.setLineWrap(true);
        instructionsArea.setWrapStyleWord(true);

        final JPanel form = new JPanel(new GridBagLayout());
        addRow(form, "Name:", nameField);
        addRow(form, "Ingredients (one per line):", new JScrollPane(ingredientsArea));
        addRow(form, "Instructions:", new JScrollPane(instructionsArea));
        addRow(form, "Prep time (minutes):", preparationTimeField);
        addRow(form, "Category (optional):", categoryField);

        final JButton saveButton = new JButton("Save");
        saveButton.addActionListener(event -> save());
        final JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(saveButton);
        footer.add(messageLabel);

        add(new JLabel("Add Recipe"), BorderLayout.NORTH);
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
            showMessage(state.getSuccessMessage(), SUCCESS_COLOR);
        }
        else {
            showMessage(state.getErrorMessage(), Color.RED);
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

    private void showMessage(String message, Color color) {
        messageLabel.setForeground(color);
        messageLabel.setText(message + " ");
    }

    /**
     * Adds a label and its field as the next row of the form.
     *
     * @param form the form panel, which holds one label and one field per row
     * @param label the label text
     * @param field the input component
     */
    private static void addRow(JPanel form, String label, JComponent field) {
        final int row = form.getComponentCount() / 2;
        final GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.NORTHWEST;
        labelConstraints.insets = new Insets(GAP, 0, GAP, PADDING);
        form.add(new JLabel(label), labelConstraints);

        final GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.anchor = GridBagConstraints.NORTHWEST;
        fieldConstraints.insets = new Insets(GAP, 0, GAP, 0);
        form.add(field, fieldConstraints);
    }
}
