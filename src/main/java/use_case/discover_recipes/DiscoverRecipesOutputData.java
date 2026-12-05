package use_case.discover_recipes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import use_case.RecipeSummary;

/**
 * The output of a successful discovery: the keyword and summaries of the recipes found.
 */
public class DiscoverRecipesOutputData {

    private final String keyword;
    private final List<RecipeSummary> results;

    /**
     * Creates the output data.
     *
     * @param keyword the keyword that was searched for
     * @param results summaries of the recipes found
     */
    public DiscoverRecipesOutputData(String keyword, List<RecipeSummary> results) {
        this.keyword = keyword;
        this.results = Collections.unmodifiableList(new ArrayList<>(results));
    }

    public String getKeyword() {
        return keyword;
    }

    public List<RecipeSummary> getResults() {
        return results;
    }
}
