package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class RecipeCollectionTest {

    private final Recipe pasta = new Recipe("p", "Tomato Pasta",
            List.of(new Ingredient("spaghetti", 400, "g"), new Ingredient("tomato", 3, "")), "Boil.", 30, "", "User");
    private final Recipe salad = new Recipe("s", "Greek Salad",
            List.of(new Ingredient("tomato", 2, ""), new Ingredient("feta", 200, "g")), "Chop.", 15, "", "User");
    private final Recipe cookies = new Recipe("c", "Cookies",
            List.of(new Ingredient("flour", 1, "cup")), "Bake.", 30, "", "User");

    @Test
    void newCollectionIsEmpty() {
        assertTrue(new RecipeCollection().getAll().isEmpty());
    }

    @Test
    void keepsInitialRecipesInOrder() {
        final RecipeCollection collection = new RecipeCollection(List.of(pasta, salad, cookies));

        assertEquals(List.of(pasta, salad, cookies), collection.getAll());
    }

    @Test
    void addReplacesRecipeWithSameId() {
        final RecipeCollection collection = new RecipeCollection(List.of(pasta));
        final Recipe renamed = new Recipe("p", "Better Pasta", List.of(), "", 0, "", "User");

        collection.add(renamed);

        assertEquals(1, collection.getAll().size());
        assertSame(renamed, collection.findById("p"));
    }

    @Test
    void removeDeletesExistingRecipe() {
        final RecipeCollection collection = new RecipeCollection(List.of(pasta, salad));

        assertTrue(collection.remove("p"));
        assertNull(collection.findById("p"));
        assertEquals(List.of(salad), collection.getAll());
    }

    @Test
    void removeReturnsFalseForUnknownId() {
        assertFalse(new RecipeCollection(List.of(pasta)).remove("missing"));
    }

    @Test
    void getAllReturnsCopy() {
        final RecipeCollection collection = new RecipeCollection(List.of(pasta));

        collection.getAll().clear();

        assertEquals(1, collection.getAll().size());
    }

    @Test
    void searchFindsByNameAndIngredient() {
        final RecipeCollection collection = new RecipeCollection(List.of(pasta, salad, cookies));

        assertEquals(List.of(pasta, salad), collection.search("Tomato"));
        assertEquals(List.of(salad), collection.search("greek"));
        assertTrue(collection.search("chicken").isEmpty());
    }
}
