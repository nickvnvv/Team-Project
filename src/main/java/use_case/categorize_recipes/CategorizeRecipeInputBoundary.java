package use_case.categorize_recipes;

/** Input Boundary for updating categories and listing saved recipes by category. */
public interface CategorizeRecipeInputBoundary {

    /**
     * Updates a saved recipe's category.
     *
     * @param inputData the selected recipe, new category and active filter
     */
    void execute(CategorizeRecipeInputData inputData);

    /**
     * Lists saved recipes whose category matches the filter, ignoring case.
     *
     * @param categoryFilter the category to match, or blank to show all recipes
     */
    void filterByCategory(String categoryFilter);
}
