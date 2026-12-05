package interface_adapter;

import use_case.RecipeSummary;

/**
 * Turns a recipe summary into the text shown in a recipe details panel.
 */
public final class RecipeDetailsFormatter {

    private static final String NEW_LINE = System.lineSeparator();

    private RecipeDetailsFormatter() {
    }

    /**
     * Formats a recipe's details: name, category, preparation time, source, ingredients
     * and instructions.
     *
     * @param summary the recipe to describe
     * @return the details text
     */
    public static String format(RecipeSummary summary) {
        String category = summary.getCategory();
        if (category.isBlank()) {
            category = "Uncategorized";
        }
        String preparationTime = "Unknown";
        if (summary.getPreparationTimeMinutes() > 0) {
            preparationTime = summary.getPreparationTimeMinutes() + " min";
        }

        final StringBuilder details = new StringBuilder();
        details.append(summary.getName()).append(NEW_LINE)
                .append("Category: ").append(category)
                .append("  |  Prep time: ").append(preparationTime)
                .append("  |  Source: ").append(summary.getSource()).append(NEW_LINE).append(NEW_LINE)
                .append("Ingredients:").append(NEW_LINE);
        for (String line : summary.getIngredientLines()) {
            details.append("  - ").append(line).append(NEW_LINE);
        }
        details.append(NEW_LINE).append("Instructions:").append(NEW_LINE).append(summary.getInstructions());
        return details.toString();
    }
}
