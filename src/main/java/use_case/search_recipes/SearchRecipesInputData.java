package use_case.search_recipes;

/**
 * The input for the Search Recipes use case.
 */
public class SearchRecipesInputData {

    private final String query;

    /**
     * Creates the input data.
     *
     * @param query the recipe name or ingredient the user typed
     */
    public SearchRecipesInputData(String query) {
        this.query = query;
    }

    public String getQuery() {
        return query;
    }
}
