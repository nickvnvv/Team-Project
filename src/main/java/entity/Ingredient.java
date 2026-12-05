package entity;

import java.util.Objects;

/**
 * An ingredient used in a recipe, for example "2 cup flour".
 */
public class Ingredient {

    private final String name;
    private final double quantity;
    private final String unit;

    /**
     * Creates a new ingredient.
     *
     * @param name the ingredient name, for example "flour"
     * @param quantity the amount needed, or 0 when the amount is unspecified
     * @param unit the unit of the amount, for example "cup"; may be empty
     * @throws NullPointerException if name or unit is null
     */
    public Ingredient(String name, double quantity, String unit) {
        this.name = Objects.requireNonNull(name, "name");
        this.quantity = quantity;
        this.unit = Objects.requireNonNull(unit, "unit");
    }

    public String getName() {
        return name;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }
}
