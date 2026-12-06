package data_access;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.Ingredient;
import entity.Recipe;
import entity.RecipeCollection;
import entity.RecipeFactory;
import use_case.add_recipe.AddRecipeDataAccessInterface;
import use_case.discover_recipes.SaveDiscoveredRecipeDataAccessInterface;
import use_case.search_recipes.SearchRecipesDataAccessInterface;

/**
 * Stores the user's recipe collection in a JSON file. All recipes are loaded when this
 * object is created and the whole file is rewritten after every change.
 *
 * <p>This class implements one small data access interface per use case (Interface
 * Segregation), so each interactor only sees the operations it needs. Teammates add
 * their interface to the {@code implements} list:
 * <ul>
 *     <li>{@code AddRecipeDataAccessInterface} (existsByName / save) - Add Recipe, Nick</li>
 *     <li>{@code CategorizeRecipeDataAccessInterface} (get / update) - Categorize Recipes, Vedant</li>
 * </ul>
 * Every method that changes the collection must call {@link #persist()}.
 */
public class FileRecipeDataAccessObject implements SearchRecipesDataAccessInterface,
        SaveDiscoveredRecipeDataAccessInterface, AddRecipeDataAccessInterface {

    private static final String KEY_ID = "id";
    private static final String KEY_NAME = "name";
    private static final String KEY_INGREDIENTS = "ingredients";
    private static final String KEY_QUANTITY = "quantity";
    private static final String KEY_UNIT = "unit";
    private static final String KEY_INSTRUCTIONS = "instructions";
    private static final String KEY_PREPARATION_TIME = "preparationTimeMinutes";
    private static final String KEY_CATEGORY = "category";
    private static final String KEY_SOURCE = "source";
    private static final int JSON_INDENT = 2;

    private final Path filePath;
    private final RecipeFactory recipeFactory;
    private final RecipeCollection recipes = new RecipeCollection();

    /**
     * Creates the data access object and loads every recipe from the file. If the file
     * does not exist yet, an empty one is created.
     *
     * @param filePath the path of the JSON file, for example "recipes.json"
     * @param recipeFactory the factory used to rebuild recipes from the file
     */
    public FileRecipeDataAccessObject(String filePath, RecipeFactory recipeFactory) {
        this.filePath = Paths.get(filePath);
        this.recipeFactory = recipeFactory;
        if (Files.exists(this.filePath)) {
            load();
        }
        else {
            persist();
        }
    }

    @Override
    public List<Recipe> getAllRecipes() {
        return recipes.getAll();
    }

    @Override
    public boolean existsById(String recipeId) {
        return recipes.findById(recipeId) != null;
    }

    @Override
    public boolean existsByName(String name) {
        final String trimmedName = name.trim();
        boolean found = false;
        for (Recipe recipe : getCollection().getAll()) {
            if (recipe.getName().trim().equalsIgnoreCase(trimmedName)) {
                found = true;
            }
        }
        return found;
    }

    @Override
    public void save(Recipe recipe) {
        recipes.add(recipe);
        persist();
    }

    /**
     * Returns the collection held in memory, for subclasses and teammates' methods.
     *
     * @return the in-memory recipe collection
     */
    protected RecipeCollection getCollection() {
        return recipes;
    }

    /**
     * Writes every recipe in the collection to the file.
     *
     * @throws UncheckedIOException if the file cannot be written
     */
    protected void persist() {
        final JSONArray array = new JSONArray();
        for (Recipe recipe : recipes.getAll()) {
            array.put(toJson(recipe));
        }
        try {
            Files.writeString(filePath, array.toString(JSON_INDENT), StandardCharsets.UTF_8);
        }
        catch (IOException ex) {
            throw new UncheckedIOException("Could not write " + filePath, ex);
        }
    }

    private void load() {
        final String text;
        try {
            text = Files.readString(filePath, StandardCharsets.UTF_8);
        }
        catch (IOException ex) {
            throw new UncheckedIOException("Could not read " + filePath, ex);
        }
        final JSONArray array = new JSONArray(text);
        for (int i = 0; i < array.length(); i++) {
            recipes.add(fromJson(array.getJSONObject(i)));
        }
    }

    private static JSONObject toJson(Recipe recipe) {
        final JSONArray ingredients = new JSONArray();
        for (Ingredient ingredient : recipe.getIngredients()) {
            ingredients.put(new JSONObject()
                    .put(KEY_NAME, ingredient.getName())
                    .put(KEY_QUANTITY, ingredient.getQuantity())
                    .put(KEY_UNIT, ingredient.getUnit()));
        }
        return new JSONObject()
                .put(KEY_ID, recipe.getRecipeId())
                .put(KEY_NAME, recipe.getName())
                .put(KEY_INGREDIENTS, ingredients)
                .put(KEY_INSTRUCTIONS, recipe.getInstructions())
                .put(KEY_PREPARATION_TIME, recipe.getPreparationTimeMinutes())
                .put(KEY_CATEGORY, recipe.getCategory())
                .put(KEY_SOURCE, recipe.getSource());
    }

    private Recipe fromJson(JSONObject json) {
        final List<Ingredient> ingredients = new ArrayList<>();
        final JSONArray ingredientArray = json.getJSONArray(KEY_INGREDIENTS);
        for (int i = 0; i < ingredientArray.length(); i++) {
            final JSONObject ingredient = ingredientArray.getJSONObject(i);
            ingredients.add(new Ingredient(ingredient.getString(KEY_NAME),
                    ingredient.optDouble(KEY_QUANTITY, 0),
                    ingredient.optString(KEY_UNIT, "")));
        }
        return recipeFactory.createWithId(json.getString(KEY_ID), json.getString(KEY_NAME), ingredients,
                json.optString(KEY_INSTRUCTIONS, ""), json.optInt(KEY_PREPARATION_TIME, 0),
                json.optString(KEY_CATEGORY, ""), json.optString(KEY_SOURCE, ""));
    }
}
