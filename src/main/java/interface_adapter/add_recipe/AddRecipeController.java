package interface_adapter.add_recipe;

import java.util.Arrays;

import use_case.add_recipe.AddRecipeInputBoundary;
import use_case.add_recipe.AddRecipeInputData;

/**
 * The Controller for the Add Recipe use case.
 */
public class AddRecipeController {

    private final AddRecipeInputBoundary addRecipeInteractor;

    /**
     * Creates the controller.
     *
     * @param addRecipeInteractor the use case to run
     */
    public AddRecipeController(AddRecipeInputBoundary addRecipeInteractor) {
        this.addRecipeInteractor = addRecipeInteractor;
    }

    /**
     * Runs the Add Recipe use case with the text from the form.
     *
     * @param name the recipe name
     * @param ingredientsText the ingredients, one per line
     * @param instructions the cooking instructions
     * @param preparationTime the preparation time in minutes, as typed
     * @param category the category; may be empty
     */
    public void execute(String name, String ingredientsText, String instructions, String preparationTime,
                        String category) {
        addRecipeInteractor.execute(new AddRecipeInputData(name, Arrays.asList(ingredientsText.split("\\R")),
                instructions, preparationTime, category));
    }
}
