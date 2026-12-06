package data_access;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import entity.Ingredient;
import entity.Pantry;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class FilePantryDataAccessObjectTest {

    @TempDir
    Path tempDir;

    @Test
    void missingFileLoadsEmptyPantry() {
        final FilePantryDataAccessObject dao =
                new FilePantryDataAccessObject(tempDir.resolve("pantry.json").toString());
        assertTrue(dao.getPantry().getIngredients().isEmpty());
        assertTrue(dao.getPantry().getExpiringIngredients().isEmpty());
    }

    @Test
    void roundTripKeepsIngredientsAndExpiringMarks() throws IOException {
        final Path file = tempDir.resolve("pantry.json");
        final Pantry pantry = new Pantry();
        pantry.add(new Ingredient("Rice"));
        pantry.add(new Ingredient("Milk"));
        pantry.add(new Ingredient("Eggs"));
        pantry.setExpiring(new Ingredient("Milk"), true);
        new FilePantryDataAccessObject(file.toString()).save(pantry);

        final JSONObject json = new JSONObject(Files.readString(file, StandardCharsets.UTF_8));
        assertEquals(List.of("Milk"), json.getJSONArray("expiring").toList());

        // A fresh DAO, as on the next app launch.
        final Pantry reloaded = new FilePantryDataAccessObject(file.toString()).getPantry();
        assertEquals(pantry.getIngredients(), reloaded.getIngredients());
        assertEquals(List.of(new Ingredient("Milk")), reloaded.getExpiringIngredients());
    }

    @Test
    void oldFileWithoutExpiringKeyStillLoads() throws IOException {
        final Path file = tempDir.resolve("pantry.json");
        Files.writeString(file, "{\"ingredients\": [\"rice\", \"  \", \"Eggs\"]}", StandardCharsets.UTF_8);

        final Pantry pantry = new FilePantryDataAccessObject(file.toString()).getPantry();
        assertEquals(List.of(new Ingredient("rice"), new Ingredient("Eggs")), pantry.getIngredients());
        assertTrue(pantry.getExpiringIngredients().isEmpty());
    }

    @Test
    void expiringMarksForMissingIngredientsAreDropped() throws IOException {
        final Path file = tempDir.resolve("pantry.json");
        Files.writeString(file, "{\"ingredients\": [\"Rice\"], \"expiring\": [\"Rice\", \"Milk\"]}",
                StandardCharsets.UTF_8);

        final Pantry pantry = new FilePantryDataAccessObject(file.toString()).getPantry();
        assertEquals(List.of(new Ingredient("Rice")), pantry.getExpiringIngredients());
    }

    @Test
    void expiringIngredientNamesComeFromTheSavedPantry() {
        final String path = tempDir.resolve("pantry.json").toString();
        final Pantry pantry = new Pantry();
        pantry.add(new Ingredient("Rice"));
        pantry.add(new Ingredient("Spinach"));
        pantry.setExpiring(new Ingredient("spinach"), true);
        new FilePantryDataAccessObject(path).save(pantry);

        assertEquals(List.of("Spinach"), new FilePantryDataAccessObject(path).getExpiringIngredientNames());
    }

    @Test
    void inMemoryDaoReportsExpiringIngredientNames() {
        final InMemoryPantryDataAccessObject dao = new InMemoryPantryDataAccessObject();
        assertTrue(dao.getExpiringIngredientNames().isEmpty());
        dao.getPantry().add(new Ingredient("Milk"));
        dao.getPantry().setExpiring(new Ingredient("Milk"), true);
        assertEquals(List.of("Milk"), dao.getExpiringIngredientNames());
    }
}
