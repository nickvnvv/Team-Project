package data_access;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import entity.Ingredient;
import entity.Recipe;
import entity.RecipeFactory;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import use_case.discover_recipes.DiscoverRecipesDataAccessInterface;
import use_case.discover_recipes.RecipeApiException;

/**
 * Reads recipes from TheMealDB (https://www.themealdb.com/api.php) using its free test key.
 *
 * <p>This class is an <b>Adapter</b> (Adapter pattern): it converts TheMealDB's JSON format,
 * where a meal has fields {@code strMeal}, {@code strIngredient1..20} and
 * {@code strMeasure1..20}, into our {@link Recipe} and {@link Ingredient} entities, so the
 * use case only ever sees {@link DiscoverRecipesDataAccessInterface}.
 */
public class MealDbRecipeDataAccessObject implements DiscoverRecipesDataAccessInterface {

    /** Prefix added to TheMealDB meal ids so they never clash with the user's own recipe ids. */
    public static final String ID_PREFIX = "mealdb-";
    /** The value stored in {@link Recipe#getSource()} for recipes from TheMealDB. */
    public static final String SOURCE = "TheMealDB";

    private static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1/";
    private static final int TIMEOUT_SECONDS = 10;
    private static final int MAX_INGREDIENTS = 20;
    private static final String KEY_MEALS = "meals";
    private static final Pattern MEASURE = Pattern.compile("^(\\d+/\\d+|\\d+(?:\\.\\d+)?(?:\\s+\\d+/\\d+)?)\\s*(.*)$");

    private final OkHttpClient client;
    private final RecipeFactory recipeFactory;

    /**
     * Creates the data access object with a default HTTP client.
     *
     * @param recipeFactory the factory used to build recipes from API results
     */
    public MealDbRecipeDataAccessObject(RecipeFactory recipeFactory) {
        this(new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build(), recipeFactory);
    }

    /**
     * Creates the data access object.
     *
     * @param client the HTTP client to send requests with
     * @param recipeFactory the factory used to build recipes from API results
     */
    public MealDbRecipeDataAccessObject(OkHttpClient client, RecipeFactory recipeFactory) {
        this.client = client;
        this.recipeFactory = recipeFactory;
    }

    @Override
    public List<Recipe> searchExternal(String keyword) throws RecipeApiException {
        return parseMeals(get("search.php", "s", keyword));
    }

    @Override
    public Recipe findExternalById(String recipeId) throws RecipeApiException {
        Recipe recipe = null;
        if (recipeId.startsWith(ID_PREFIX)) {
            final List<Recipe> meals = parseMeals(get("lookup.php", "i", recipeId.substring(ID_PREFIX.length())));
            if (!meals.isEmpty()) {
                recipe = meals.get(0);
            }
        }
        return recipe;
    }

    /**
     * Sends a GET request to a TheMealDB endpoint and returns the response body.
     *
     * @param endpoint the endpoint, for example "search.php"
     * @param parameter the query parameter name
     * @param value the query parameter value
     * @return the response body
     * @throws RecipeApiException if the request fails or the response is not successful
     */
    private String get(String endpoint, String parameter, String value) throws RecipeApiException {
        final HttpUrl url = HttpUrl.get(BASE_URL).newBuilder()
                .addPathSegment(endpoint)
                .addQueryParameter(parameter, value)
                .build();
        final Request request = new Request.Builder().url(url).build();
        try (Response response = client.newCall(request).execute()) {
            final ResponseBody body = response.body();
            if (!response.isSuccessful() || body == null) {
                throw new RecipeApiException("TheMealDB answered with HTTP " + response.code(), null);
            }
            return body.string();
        }
        catch (IOException ex) {
            throw new RecipeApiException("Could not reach TheMealDB", ex);
        }
    }

    /**
     * Adapts a TheMealDB response body into recipes.
     *
     * @param responseBody the JSON returned by TheMealDB
     * @return the recipes it contains; empty if {@code meals} is null
     * @throws RecipeApiException if the body is not valid TheMealDB JSON
     */
    List<Recipe> parseMeals(String responseBody) throws RecipeApiException {
        final List<Recipe> recipes = new ArrayList<>();
        try {
            final JSONArray meals = new JSONObject(responseBody).optJSONArray(KEY_MEALS);
            if (meals != null) {
                for (int i = 0; i < meals.length(); i++) {
                    recipes.add(toRecipe(meals.getJSONObject(i)));
                }
            }
        }
        catch (JSONException ex) {
            throw new RecipeApiException("TheMealDB sent an unexpected response", ex);
        }
        return recipes;
    }

    private Recipe toRecipe(JSONObject meal) {
        final List<Ingredient> ingredients = new ArrayList<>();
        for (int i = 1; i <= MAX_INGREDIENTS; i++) {
            final String name = clean(meal.optString("strIngredient" + i));
            if (!name.isEmpty()) {
                ingredients.add(toIngredient(name, clean(meal.optString("strMeasure" + i))));
            }
        }
        return recipeFactory.createWithId(ID_PREFIX + meal.getString("idMeal"), clean(meal.optString("strMeal")),
                ingredients, clean(meal.optString("strInstructions")), 0, clean(meal.optString("strCategory")),
                SOURCE);
    }

    /**
     * Splits a TheMealDB measure such as "1 1/2 cups", "200g" or "pinch" into a quantity
     * and a unit.
     *
     * @param name the ingredient name
     * @param measure the measure text
     * @return the ingredient
     */
    static Ingredient toIngredient(String name, String measure) {
        final Matcher matcher = MEASURE.matcher(measure);
        Ingredient ingredient = new Ingredient(name, 0, measure);
        if (matcher.matches()) {
            ingredient = new Ingredient(name, parseQuantity(matcher.group(1)), matcher.group(2).trim());
        }
        return ingredient;
    }

    private static double parseQuantity(String text) {
        double quantity = 0;
        for (String part : text.split("\\s+")) {
            final int slash = part.indexOf('/');
            if (slash < 0) {
                quantity += Double.parseDouble(part);
            }
            else {
                final double denominator = Double.parseDouble(part.substring(slash + 1));
                if (denominator > 0) {
                    quantity += Double.parseDouble(part.substring(0, slash)) / denominator;
                }
            }
        }
        return quantity;
    }

    private static String clean(String text) {
        String cleaned = "";
        if (text != null && !"null".equals(text)) {
            cleaned = text.trim();
        }
        return cleaned;
    }
}
