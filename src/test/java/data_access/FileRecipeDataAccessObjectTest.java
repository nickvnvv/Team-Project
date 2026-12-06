package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import entity.Ingredient;
import entity.Recipe;
import entity.RecipeFactory;

class FileRecipeDataAccessObjectTest {

    @TempDir
    Path tempDir;

    @Test
    void createsEmptyFileWhenMissing() throws IOException {
        final Path file = tempDir.resolve("recipes.json");

        final FileRecipeDataAccessObject dao = new FileRecipeDataAccessObject(file.toString(), new RecipeFactory());

        assertTrue(dao.getAllRecipes().isEmpty());
        assertEquals("[]", Files.readString(file).trim());
    }

    @Test
    void loadsRecipesFromFile() throws IOException {
        final Path file = tempDir.resolve("recipes.json");
        Files.writeString(file, "[{\"id\": \"r1\", \"name\": \"Toast\", \"instructions\": \"Toast it.\","
                + " \"preparationTimeMinutes\": 5, \"category\": \"Breakfast\", \"source\": \"User\","
                + " \"ingredients\": [{\"name\": \"bread\", \"quantity\": 2, \"unit\": \"slice\"}]}]",
                StandardCharsets.UTF_8);

        final List<Recipe> recipes = new FileRecipeDataAccessObject(file.toString(), new RecipeFactory())
                .getAllRecipes();

        assertEquals(1, recipes.size());
        final Recipe toast = recipes.get(0);
        assertEquals("r1", toast.getRecipeId());
        assertEquals("Toast", toast.getName());
        assertEquals(5, toast.getPreparationTimeMinutes());
        assertEquals("bread", toast.getIngredients().get(0).getName());
        assertEquals(2, toast.getIngredients().get(0).getQuantity());
        assertEquals("slice", toast.getIngredients().get(0).getUnit());
    }

    @Test
    void persistRoundTripsRecipes() throws IOException {
        final Path file = tempDir.resolve("recipes.json");
        Files.writeString(file, "[{\"id\": \"r1\", \"name\": \"Toast\", \"ingredients\": [{\"name\": \"bread\"}]}]",
                StandardCharsets.UTF_8);
        final FileRecipeDataAccessObject dao = new FileRecipeDataAccessObject(file.toString(), new RecipeFactory());

        dao.persist();
        final Recipe reloaded = new FileRecipeDataAccessObject(file.toString(), new RecipeFactory())
                .getAllRecipes().get(0);

        assertEquals("Toast", reloaded.getName());
        assertEquals("", reloaded.getInstructions());
        assertEquals("bread", reloaded.getIngredients().get(0).getName());
    }

    @Test
    void unreadableFileThrows() throws IOException {
        final Path directory = Files.createDirectory(tempDir.resolve("recipes.json"));

        assertThrows(UncheckedIOException.class,
            () -> new FileRecipeDataAccessObject(directory.toString(), new RecipeFactory()));
    }

    @Test
    void saveWritesThroughToFile() {
        final String file = tempDir.resolve("recipes.json").toString();
        final RecipeFactory factory = new RecipeFactory();
        final FileRecipeDataAccessObject dao = new FileRecipeDataAccessObject(file, factory);
        final Recipe soup = factory.create("Lentil Soup", List.of(new Ingredient("lentils", 1, "cup")),
                "Simmer.", 35, "Soup", "User");

        assertFalse(dao.existsById(soup.getRecipeId()));
        dao.save(soup);

        final FileRecipeDataAccessObject reloaded = new FileRecipeDataAccessObject(file, factory);
        assertTrue(reloaded.existsById(soup.getRecipeId()));
        assertEquals("Lentil Soup", reloaded.getAllRecipes().get(0).getName());
        assertEquals(35, reloaded.getAllRecipes().get(0).getPreparationTimeMinutes());
    }

    @Test
    void existsByNameIgnoresCaseAndSurvivesReload() {
        final String file = tempDir.resolve("recipes.json").toString();
        final RecipeFactory factory = new RecipeFactory();
        final FileRecipeDataAccessObject dao = new FileRecipeDataAccessObject(file, factory);

        assertFalse(dao.existsByName("Lentil Soup"));
        dao.save(factory.create("Lentil Soup", List.of(new Ingredient("lentils", 1, "cup")),
                "Simmer.", 35, "Soup", "User"));

        final FileRecipeDataAccessObject reloaded = new FileRecipeDataAccessObject(file, factory);
        assertTrue(reloaded.existsByName("  lentil SOUP "));
        assertFalse(reloaded.existsByName("Lentil Stew"));
    }

    @Test
    void updatesSavedRecipeInPlaceAndPersistsItsCategory() throws IOException {
        final Path file = tempDir.resolve("recipes.json");
        Files.writeString(file, "[{\"id\":\"r1\",\"name\":\"Toast\",\"ingredients\":[]}]", StandardCharsets.UTF_8);
        final RecipeFactory factory = new RecipeFactory();
        final FileRecipeDataAccessObject dao = new FileRecipeDataAccessObject(file.toString(), factory);
        final Recipe soup = factory.create("Soup", List.of(), "Simmer.", 30, "Lunch", "User");
        dao.save(soup);
        assertEquals("", dao.getRecipe("r1").getCategory());
        final Recipe updated = factory.createWithId("r1", "Toast", List.of(), "", 0, "Breakfast", "");

        assertTrue(dao.updateRecipe(updated));
        assertEquals(List.of(updated, soup), dao.getAllRecipes());

        final FileRecipeDataAccessObject reloaded = new FileRecipeDataAccessObject(file.toString(), factory);
        assertEquals("Breakfast", reloaded.getRecipe("r1").getCategory());
        assertEquals(List.of("r1", soup.getRecipeId()), reloaded.getAllRecipes().stream()
                .map(Recipe::getRecipeId).collect(Collectors.toList()));
        assertEquals("Lunch", reloaded.getRecipe(soup.getRecipeId()).getCategory());
    }

    @Test
    void updatingMissingRecipeDoesNotInsertItOrRewriteFile() throws IOException {
        final Path file = tempDir.resolve("recipes.json");
        final RecipeFactory factory = new RecipeFactory();
        final FileRecipeDataAccessObject dao = new FileRecipeDataAccessObject(file.toString(), factory);
        final Recipe missing = factory.create("Toast", List.of(), "Toast it.", 5, "Breakfast", "User");
        final String originalJson = Files.readString(file);

        assertFalse(dao.updateRecipe(missing));
        assertNull(dao.getRecipe(missing.getRecipeId()));
        assertEquals(originalJson, Files.readString(file));
    }

    @Test
    void failedUpdateRestoresOriginalRecipeAndCanBeRetried() throws IOException {
        final Path directory = Files.createDirectory(tempDir.resolve("collection"));
        final String file = directory.resolve("recipes.json").toString();
        final RecipeFactory factory = new RecipeFactory();
        final FileRecipeDataAccessObject dao = new FileRecipeDataAccessObject(file, factory);
        final Recipe saved = factory.createWithId("r1", "Toast", List.of(), "Toast it.", 5, "Breakfast", "User");
        final Recipe updated = factory.createWithId("r1", "Toast", List.of(), "Toast it.", 5, "Snack", "User");
        dao.save(saved);
        final Path relocated = Files.move(directory, tempDir.resolve("relocated"));

        assertThrows(UncheckedIOException.class, () -> dao.updateRecipe(updated));
        assertSame(saved, dao.getRecipe("r1"));

        Files.move(relocated, directory);
        assertEquals("Breakfast", new FileRecipeDataAccessObject(file, factory).getRecipe("r1").getCategory());
        assertTrue(dao.updateRecipe(updated));
        assertEquals("Snack", new FileRecipeDataAccessObject(file, factory).getRecipe("r1").getCategory());
    }
}
