package interface_adapter.search_recipes;

import java.util.ArrayList;
import java.util.List;

/**
 * The state of the Search Recipes view: the query, the matching recipe names, the
 * details text of each match (same order), and any error message.
 */
public class SearchRecipesState {

    private String query = "";
    private List<String> resultNames = new ArrayList<>();
    private List<String> resultDetails = new ArrayList<>();
    private String errorMessage = "";

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public List<String> getResultNames() {
        return resultNames;
    }

    public void setResultNames(List<String> resultNames) {
        this.resultNames = new ArrayList<>(resultNames);
    }

    public List<String> getResultDetails() {
        return resultDetails;
    }

    public void setResultDetails(List<String> resultDetails) {
        this.resultDetails = new ArrayList<>(resultDetails);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
