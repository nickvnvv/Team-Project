package use_case.add_recipe;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import entity.Ingredient;
import entity.Recipe;
import entity.RecipeFactory;

/**
 * Adds a recipe the user typed in to their collection. The recipe needs a name, at least
 * one ingredient, instructions and a positive whole preparation time, and its name must
 * not already be used (ignoring case).
 */
public class AddRecipeInteractor implements AddRecipeInputBoundary {

    /** The source recorded for recipes the user entered themselves. */
    public static final String SOURCE_USER = "User";
    /** Shown when the name is missing. */
    public static final String MISSING_NAME_MESSAGE = "Please enter a recipe name.";
    /** Shown when there are no ingredients. */
    public static final String MISSING_INGREDIENTS_MESSAGE = "Please enter at least one ingredient.";
    /** Shown when the instructions are missing. */
    public static final String MISSING_INSTRUCTIONS_MESSAGE = "Please enter the instructions.";
    /** Shown when the preparation time is not a positive whole number. */
    public static final String INVALID_TIME_MESSAGE =
            "Preparation time must be a positive whole number of minutes.";

    private static final int INVALID_TIME = -1;
    private static final int MAX_LINE_PARTS = 3;
    private static final String WHITESPACE = "\\s+";
    private static final Pattern DECIMAL = Pattern.compile("\\d+(\\.\\d+)?");
    private static final Pattern FRACTION = Pattern.compile("\\d+/0*[1-9]\\d*");

    private final AddRecipeDataAccessInterface recipeDataAccessObject;
    private final AddRecipeOutputBoundary addRecipePresenter;
    private final RecipeFactory recipeFactory;

    /**
     * Creates the interactor.
     *
     * @param recipeDataAccessObject the user's recipe collection
     * @param addRecipePresenter where the result is sent
     * @param recipeFactory the factory that creates the new recipe
     */
    public AddRecipeInteractor(AddRecipeDataAccessInterface recipeDataAccessObject,
                               AddRecipeOutputBoundary addRecipePresenter, RecipeFactory recipeFactory) {
        this.recipeDataAccessObject = recipeDataAccessObject;
        this.addRecipePresenter = addRecipePresenter;
        this.recipeFactory = recipeFactory;
    }

    @Override
    public void execute(AddRecipeInputData inputData) {
        final String name = inputData.getName().trim();
        final List<String> ingredientLines = nonBlankLines(inputData.getIngredientLines());
        final String instructions = inputData.getInstructions().trim();
        final int preparationTimeMinutes = parsePreparationTime(inputData.getPreparationTime());

        final String errorMessage = findError(name, ingredientLines, instructions, preparationTimeMinutes);
        if (errorMessage.isEmpty()) {
            final List<Ingredient> ingredients = new ArrayList<>();
            for (String line : ingredientLines) {
                ingredients.add(toIngredient(line));
            }
            final Recipe recipe = recipeFactory.create(name, ingredients, instructions, preparationTimeMinutes,
                    inputData.getCategory().trim(), SOURCE_USER);
            recipeDataAccessObject.save(recipe);
            addRecipePresenter.prepareSuccessView(new AddRecipeOutputData(recipe.getName(), ingredients.size()));
        }
        else {
            addRecipePresenter.prepareFailView(errorMessage);
        }
    }

    /**
     * Checks the trimmed input and returns the first problem found.
     *
     * @param name the trimmed recipe name
     * @param ingredientLines the non-blank ingredient lines
     * @param instructions the trimmed instructions
     * @param preparationTimeMinutes the parsed preparation time, or a negative number if invalid
     * @return the error message, or an empty string if the recipe can be saved
     */
    private String findError(String name, List<String> ingredientLines, String instructions,
                             int preparationTimeMinutes) {
        String errorMessage = "";
        if (name.isEmpty()) {
            errorMessage = MISSING_NAME_MESSAGE;
        }
        else if (ingredientLines.isEmpty()) {
            errorMessage = MISSING_INGREDIENTS_MESSAGE;
        }
        else if (instructions.isEmpty()) {
            errorMessage = MISSING_INSTRUCTIONS_MESSAGE;
        }
        else if (preparationTimeMinutes <= 0) {
            errorMessage = INVALID_TIME_MESSAGE;
        }
        else if (recipeDataAccessObject.existsByName(name)) {
            errorMessage = "A recipe named \"" + name + "\" already exists.";
        }
        return errorMessage;
    }

    private static List<String> nonBlankLines(List<String> lines) {
        final List<String> result = new ArrayList<>();
        for (String line : lines) {
            if (!line.isBlank()) {
                result.add(line.trim());
            }
        }
        return result;
    }

    private static int parsePreparationTime(String text) {
        int minutes;
        try {
            minutes = Integer.parseInt(text.trim());
        }
        catch (NumberFormatException ex) {
            minutes = INVALID_TIME;
        }
        return minutes;
    }

    /**
     * Turns one ingredient line into an ingredient. "2 cup flour" has quantity 2, unit "cup"
     * and name "flour"; "3 eggs" has no unit; a line that does not start with a number,
     * such as "salt to taste", is all name with no quantity.
     *
     * @param line one trimmed, non-blank ingredient line
     * @return the ingredient
     */
    private static Ingredient toIngredient(String line) {
        final String[] parts = line.split(WHITESPACE, MAX_LINE_PARTS);
        Ingredient ingredient = new Ingredient(line, 0, "");
        if (parts.length > 1 && isQuantity(parts[0])) {
            final double quantity = parseQuantity(parts[0]);
            if (parts.length == MAX_LINE_PARTS) {
                ingredient = new Ingredient(parts[2], quantity, parts[1]);
            }
            else {
                ingredient = new Ingredient(parts[1], quantity, "");
            }
        }
        return ingredient;
    }

    private static boolean isQuantity(String text) {
        return DECIMAL.matcher(text).matches() || FRACTION.matcher(text).matches();
    }

    private static double parseQuantity(String text) {
        final double quantity;
        final int slash = text.indexOf('/');
        if (slash >= 0) {
            quantity = Double.parseDouble(text.substring(0, slash)) / Double.parseDouble(text.substring(slash + 1));
        }
        else {
            quantity = Double.parseDouble(text);
        }
        return quantity;
    }
}
