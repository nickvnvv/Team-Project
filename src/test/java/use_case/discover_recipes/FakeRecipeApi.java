package use_case.discover_recipes;

import java.util.ArrayList;
import java.util.List;

import entity.Recipe;

/**
 * A fake external recipe database for tests: returns fixed recipes, or always fails when
 * it is "offline". No network is used.
 */
class FakeRecipeApi implements DiscoverRecipesDataAccessInterface {

    private final List<Recipe> recipes;
    private final boolean offline;
    private final List<String> requests = new ArrayList<>();

    FakeRecipeApi(List<Recipe> recipes, boolean offline) {
        this.recipes = recipes;
        this.offline = offline;
    }

    List<String> getRequests() {
        return requests;
    }

    @Override
    public List<Recipe> searchExternal(String keyword) throws RecipeApiException {
        requests.add(keyword);
        failIfOffline();
        return recipes;
    }

    @Override
    public Recipe findExternalById(String recipeId) throws RecipeApiException {
        requests.add(recipeId);
        failIfOffline();
        Recipe found = null;
        for (Recipe recipe : recipes) {
            if (recipe.getRecipeId().equals(recipeId)) {
                found = recipe;
            }
        }
        return found;
    }

    private void failIfOffline() throws RecipeApiException {
        if (offline) {
            throw new RecipeApiException("offline", null);
        }
    }
}
