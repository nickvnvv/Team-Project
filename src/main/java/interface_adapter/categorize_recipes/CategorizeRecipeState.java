package interface_adapter.categorize_recipes;

import java.util.List;

import use_case.RecipeSummary;

/** The recipes displayed by the view and the latest feedback. */
public class CategorizeRecipeState {

    private List<RecipeSummary> recipes = List.of();
    private String message = "";
    private String errorMessage = "";

    public List<RecipeSummary> getRecipes() {
        return recipes;
    }

    public void setRecipes(List<RecipeSummary> recipes) {
        this.recipes = List.copyOf(recipes);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
