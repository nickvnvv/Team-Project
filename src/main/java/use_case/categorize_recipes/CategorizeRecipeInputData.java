package use_case.categorize_recipes;

/** The selected recipe, its new category and the currently applied category filter. */
public class CategorizeRecipeInputData {

    private final String recipeId;
    private final String category;
    private final String categoryFilter;

    /**
     * Creates the input for a category change.
     *
     * @param recipeId the selected recipe's id, or null if there is no selection
     * @param category the category to assign
     * @param categoryFilter the active filter, or blank to show all recipes
     */
    public CategorizeRecipeInputData(String recipeId, String category, String categoryFilter) {
        this.recipeId = recipeId;
        this.category = category;
        this.categoryFilter = categoryFilter;
    }

    public String getRecipeId() {
        return recipeId;
    }

    public String getCategory() {
        return category;
    }

    public String getCategoryFilter() {
        return categoryFilter;
    }
}
