package interface_adapter.add_recipe;

/**
 * The state of the Add Recipe view: the text in each form field, and the error or
 * confirmation message to show (at most one of them is non-empty).
 */
public class AddRecipeState {

    private String name = "";
    private String ingredientsText = "";
    private String instructions = "";
    private String preparationTime = "";
    private String category = "";
    private String errorMessage = "";
    private String successMessage = "";

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIngredientsText() {
        return ingredientsText;
    }

    public void setIngredientsText(String ingredientsText) {
        this.ingredientsText = ingredientsText;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getPreparationTime() {
        return preparationTime;
    }

    public void setPreparationTime(String preparationTime) {
        this.preparationTime = preparationTime;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    /**
     * Empties every form field, for example after the recipe was saved.
     */
    public void clearForm() {
        name = "";
        ingredientsText = "";
        instructions = "";
        preparationTime = "";
        category = "";
    }
}
