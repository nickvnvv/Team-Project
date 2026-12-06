package view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The parts of a recipe's details text (as written by the details formatter), read back
 * so a view can lay them out: title, summary line, ingredients and instructions. Text in
 * any other shape is kept whole and shown as it is.
 */
final class RecipeDetails {

    private static final String CATEGORY_PREFIX = "Category: ";
    private static final String FIELD_SEPARATOR = "  |  ";
    private static final String INGREDIENTS_HEADING = "Ingredients:";
    private static final String INSTRUCTIONS_HEADING = "Instructions:";
    private static final String INGREDIENT_PREFIX = "- ";
    private static final String MIDDLE_DOT = "\u00B7";
    private static final String DOT = " " + MIDDLE_DOT + " ";

    private final String text;
    private final String title;
    private final String summary;
    private final List<String> ingredients;
    private final String instructions;
    private final boolean structured;

    private RecipeDetails(String text) {
        this.text = text;
        final List<String> lines = List.of(text.split("\\R", -1));
        final int ingredientsLine = lines.indexOf(INGREDIENTS_HEADING);
        final int instructionsLine = lines.subList(ingredientsLine + 1, lines.size()).indexOf(INSTRUCTIONS_HEADING)
                + ingredientsLine + 1;
        structured = ingredientsLine > 0 && instructionsLine > ingredientsLine;

        String parsedTitle = "";
        String parsedSummary = "";
        final List<String> parsedIngredients = new ArrayList<>();
        String parsedInstructions = "";
        if (structured) {
            parsedTitle = lines.get(0);
            if (lines.get(1).startsWith(CATEGORY_PREFIX)) {
                parsedSummary = lines.get(1);
            }
            for (String line : lines.subList(ingredientsLine + 1, instructionsLine)) {
                if (line.strip().startsWith(INGREDIENT_PREFIX)) {
                    parsedIngredients.add(line.strip().substring(INGREDIENT_PREFIX.length()));
                }
            }
            parsedInstructions = String.join("\n", lines.subList(instructionsLine + 1, lines.size())).strip();
        }
        title = parsedTitle;
        summary = parsedSummary;
        ingredients = Collections.unmodifiableList(parsedIngredients);
        instructions = parsedInstructions;
    }

    /**
     * Reads a recipe's details text.
     *
     * @param text the details text
     * @return its parts
     */
    static RecipeDetails parse(String text) {
        return new RecipeDetails(text);
    }

    /**
     * Describes a recipe in one short line for a list, such as "Dessert · 6 ingredients".
     *
     * @param category the recipe's category, blank if it has none
     * @param ingredientCount how many ingredients it has
     * @return the description
     */
    static String describe(String category, int ingredientCount) {
        String shownCategory = category;
        if (shownCategory.isBlank()) {
            shownCategory = "Uncategorized";
        }
        String noun = " ingredients";
        if (ingredientCount == 1) {
            noun = " ingredient";
        }
        return shownCategory + DOT + ingredientCount + noun;
    }

    /**
     * Describes this recipe in one short line for a list.
     *
     * @return the description, or a blank string if the text could not be read
     */
    String describe() {
        String description = "";
        if (structured) {
            String category = "";
            final String[] fields = summary.split(FIELD_SEPARATOR.replace("|", "\\|"));
            if (fields[0].startsWith(CATEGORY_PREFIX)) {
                category = fields[0].substring(CATEGORY_PREFIX.length());
            }
            description = describe(category, ingredients.size());
        }
        return description;
    }

    /**
     * Whether the text had the expected sections, so the parts below are meaningful.
     *
     * @return true if the text was read into parts
     */
    boolean isStructured() {
        return structured;
    }

    String getText() {
        return text;
    }

    String getTitle() {
        return title;
    }

    /**
     * The summary line with its separators softened, for example
     * "Category: Dessert · Prep time: 20 min · Source: Mine".
     *
     * @return the summary, or a blank string if there is none
     */
    String getSummary() {
        return summary.replace(FIELD_SEPARATOR, DOT);
    }

    List<String> getIngredients() {
        return ingredients;
    }

    String getInstructions() {
        return instructions;
    }
}
