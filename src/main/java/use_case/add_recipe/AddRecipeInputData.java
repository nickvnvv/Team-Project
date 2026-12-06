package use_case.add_recipe;

import java.util.ArrayList;
import java.util.List;

/**
 * The input for adding a recipe: the text the user typed into the Add Recipe form.
 */
public class AddRecipeInputData {

    private final String name;
    private final List<String> ingredientLines;
    private final String instructions;
    private final String preparationTime;
    private final String category;

    /**
     * Creates the input data.
     *
     * @param name the recipe name
     * @param ingredientLines one ingredient per line, for example "2 cup flour"
     * @param instructions the cooking instructions
     * @param preparationTime the preparation time in minutes, as typed
     * @param category the category; may be empty
     */
    public AddRecipeInputData(String name, List<String> ingredientLines, String instructions,
                              String preparationTime, String category) {
        this.name = name;
        this.ingredientLines = new ArrayList<>(ingredientLines);
        this.instructions = instructions;
        this.preparationTime = preparationTime;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public List<String> getIngredientLines() {
        return new ArrayList<>(ingredientLines);
    }

    public String getInstructions() {
        return instructions;
    }

    public String getPreparationTime() {
        return preparationTime;
    }

    public String getCategory() {
        return category;
    }
}
