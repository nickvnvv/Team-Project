package use_case.search_recipes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import use_case.RecipeSummary;

/**
 * The output of a successful search: the query and summaries of the matching recipes.
 */
public class SearchRecipesOutputData {

    private final String query;
    private final List<RecipeSummary> results;

    /**
     * Creates the output data.
     *
     * @param query the query that was searched for
     * @param results summaries of the matching recipes
     */
    public SearchRecipesOutputData(String query, List<RecipeSummary> results) {
        this.query = query;
        this.results = Collections.unmodifiableList(new ArrayList<>(results));
    }

    public String getQuery() {
        return query;
    }

    public List<RecipeSummary> getResults() {
        return results;
    }
}
