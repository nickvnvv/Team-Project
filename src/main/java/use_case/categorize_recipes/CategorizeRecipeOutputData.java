package use_case.categorize_recipes;

import java.util.List;

import use_case.RecipeSummary;

/** The matching saved recipes and feedback from the latest category operation. */
public class CategorizeRecipeOutputData {

    private final List<RecipeSummary> recipes;
    private final String message;

    /**
     * Creates the output data.
     *
     * @param recipes summaries of recipes matching the filter
     * @param message feedback to display, or an empty string
     */
    public CategorizeRecipeOutputData(List<RecipeSummary> recipes, String message) {
        this.recipes = List.copyOf(recipes);
        this.message = message;
    }

    public List<RecipeSummary> getRecipes() {
        return recipes;
    }

    public String getMessage() {
        return message;
    }
}
