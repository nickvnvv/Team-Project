package use_case.discover_recipes;

/**
 * The input for the Discover Recipes use case.
 */
public class DiscoverRecipesInputData {

    private final String keyword;

    /**
     * Creates the input data.
     *
     * @param keyword the meal name or keyword to look up in the external recipe database
     */
    public DiscoverRecipesInputData(String keyword) {
        this.keyword = keyword;
    }

    public String getKeyword() {
        return keyword;
    }
}
