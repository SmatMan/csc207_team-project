package data_access;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import entity.FavouriteList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.favourites.FavouriteRecipeData;
import use_case.favourites.FavouritesStorageException;

import static org.junit.jupiter.api.Assertions.*;

class FileFavouritesDataAccessObjectTest {

    @TempDir
    Path tempDir;

    @Test
    void missingFileLoadsNoFavourites() {
        final FileFavouritesDataAccessObject dao =
                new FileFavouritesDataAccessObject(tempDir.resolve("favourites.json").toString());
        assertTrue(dao.getFavouriteList().isEmpty());
        assertTrue(dao.getFavourites().isEmpty());
    }

    @Test
    void roundTripKeepsIdsDetailsAndOrder() throws FavouritesStorageException {
        final Path file = tempDir.resolve("favourites.json");
        final FileFavouritesDataAccessObject dao = new FileFavouritesDataAccessObject(file.toString());
        final FavouriteList list = dao.getFavouriteList();
        list.addRecipeId(30);
        dao.saveRecipeDetails(new FavouriteRecipeData(30, "Stew \"Deluxe\"", "http://img/30.jpg"));
        list.addRecipeId(10);
        dao.saveRecipeDetails(new FavouriteRecipeData(10, "Tacos", ""));
        dao.save(list);

        // A fresh DAO, as on the next app launch.
        final FileFavouritesDataAccessObject reloaded = new FileFavouritesDataAccessObject(file.toString());
        assertEquals(List.of(30, 10), reloaded.getFavouriteList().getRecipeIds());
        assertEquals(List.of(new FavouriteRecipeData(30, "Stew \"Deluxe\"", "http://img/30.jpg"),
                new FavouriteRecipeData(10, "Tacos", "")), reloaded.getFavourites());
    }

    @Test
    void removedRecipesStayRemovedAfterReload() throws FavouritesStorageException {
        final Path file = tempDir.resolve("favourites.json");
        final FileFavouritesDataAccessObject dao = new FileFavouritesDataAccessObject(file.toString());
        dao.getFavouriteList().addRecipeId(1);
        dao.saveRecipeDetails(new FavouriteRecipeData(1, "Soup", ""));
        dao.getFavouriteList().addRecipeId(2);
        dao.saveRecipeDetails(new FavouriteRecipeData(2, "Salad", ""));
        dao.save(dao.getFavouriteList());

        dao.getFavouriteList().removeRecipeId(1);
        dao.save(dao.getFavouriteList());

        final FileFavouritesDataAccessObject reloaded = new FileFavouritesDataAccessObject(file.toString());
        assertEquals(List.of(2), reloaded.getFavouriteList().getRecipeIds());
        assertEquals(1, reloaded.getFavourites().size());
    }

    @Test
    void brokenEntriesAreSkipped() throws IOException {
        final Path file = tempDir.resolve("favourites.json");
        Files.writeString(file, "{\"favourites\": ["
                + "{\"id\": 1, \"name\": \"Soup\", \"imageUrl\": \"u\"},"
                + "{\"id\": 0, \"name\": \"Bad id\"},"
                + "{\"id\": 2, \"name\": \"  \"},"
                + "{\"name\": \"No id\"},"
                + "\"not an object\","
                + "{\"id\": 1, \"name\": \"Soup again\"},"
                + "{\"id\": 3, \"name\": \"Pie\"}"
                + "]}", StandardCharsets.UTF_8);

        final FileFavouritesDataAccessObject dao = new FileFavouritesDataAccessObject(file.toString());

        assertEquals(List.of(1, 3), dao.getFavouriteList().getRecipeIds());
        assertEquals("Soup", dao.getFavourites().get(0).getName());
        assertEquals("", dao.getFavourites().get(1).getImageUrl());
    }

    @Test
    void fileWithoutFavouritesKeyLoadsNoFavourites() throws IOException {
        final Path file = tempDir.resolve("favourites.json");
        Files.writeString(file, "{}", StandardCharsets.UTF_8);
        assertTrue(new FileFavouritesDataAccessObject(file.toString()).getFavouriteList().isEmpty());
    }

    @Test
    void failedWriteThrowsStorageException() {
        // The folder doesn't exist, so writing the file fails.
        final FileFavouritesDataAccessObject dao =
                new FileFavouritesDataAccessObject(tempDir.resolve("no-such-folder/favourites.json").toString());
        dao.getFavouriteList().addRecipeId(1);
        dao.saveRecipeDetails(new FavouriteRecipeData(1, "Soup", ""));
        assertThrows(FavouritesStorageException.class, () -> dao.save(dao.getFavouriteList()));
    }
}
