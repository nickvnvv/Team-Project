package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class IngredientTest {

    @Test
    void storesNameQuantityAndUnit() {
        final Ingredient ingredient = new Ingredient("flour", 1.5, "cup");

        assertEquals("flour", ingredient.getName());
        assertEquals(1.5, ingredient.getQuantity());
        assertEquals("cup", ingredient.getUnit());
    }

    @Test
    void rejectsNullName() {
        assertThrows(NullPointerException.class, () -> new Ingredient(null, 1, "cup"));
    }

    @Test
    void rejectsNullUnit() {
        assertThrows(NullPointerException.class, () -> new Ingredient("flour", 1, null));
    }
}
