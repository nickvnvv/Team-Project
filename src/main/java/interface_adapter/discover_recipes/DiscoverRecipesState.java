package interface_adapter.discover_recipes;

import java.util.ArrayList;
import java.util.List;

/**
 * The state of the Discover Recipes view: the keyword, the recipes found (ids, names and
 * details text in the same order), an error message and a status message.
 */
public class DiscoverRecipesState {

    private String keyword = "";
    private List<String> resultIds = new ArrayList<>();
    private List<String> resultNames = new ArrayList<>();
    private List<String> resultDetails = new ArrayList<>();
    private String errorMessage = "";
    private String statusMessage = "";

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public List<String> getResultIds() {
        return resultIds;
    }

    public void setResultIds(List<String> resultIds) {
        this.resultIds = new ArrayList<>(resultIds);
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

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }
}
