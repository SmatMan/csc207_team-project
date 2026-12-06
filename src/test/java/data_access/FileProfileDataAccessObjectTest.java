package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import entity.Ingredient;
import entity.Intolerance;
import entity.UserProfile;
import use_case.profile_shared.ProfileStorageException;

class FileProfileDataAccessObjectTest {

    // JUnit supplies a fresh temporary folder for each test.
    // The tests write to the temporary folder's profiles.json.
    @TempDir
    Path tempDir;

    // The first save under a name should succeed.
    @Test
    void savesANewProfile() throws ProfileStorageException {
        final FileProfileDataAccessObject dataAccess =
                new FileProfileDataAccessObject(tempDir.resolve("profiles.json").toString());
        final UserProfile profile = new UserProfile("Home",
                List.of(new Intolerance("Dairy", List.of(new Ingredient("Milk")))));

        assertTrue(dataAccess.saveIfNameAvailable("home", profile));
    }

    // Saving again with that name should return false.
    @Test
    void rejectsATakenName() throws ProfileStorageException {
        final FileProfileDataAccessObject dataAccess =
                new FileProfileDataAccessObject(tempDir.resolve("profiles.json").toString());
        dataAccess.saveIfNameAvailable("home", new UserProfile("Home", List.of()));

        assertFalse(dataAccess.saveIfNameAvailable("home", new UserProfile("Home", List.of())));
    }

    // Reopen the same file with a fresh DAO to verify the write.
    // The reopened DAO should find the name taken.
    // The file should also contain the saved ingredient.
    @Test
    void savedProfilesAreReloadedFromDisk() throws ProfileStorageException, IOException {
        final String path = tempDir.resolve("profiles.json").toString();
        final UserProfile profile = new UserProfile("Home",
                List.of(new Intolerance("Dairy", List.of(new Ingredient("Milk")))));
        profile.exclude(new Ingredient("Milk"));
        new FileProfileDataAccessObject(path).saveIfNameAvailable("home", profile);

        final FileProfileDataAccessObject reloaded = new FileProfileDataAccessObject(path);

        assertFalse(reloaded.saveIfNameAvailable("home", new UserProfile("Home", List.of())));
        assertTrue(Files.readString(Path.of(path)).contains("Milk"));
    }

    @Test
    void getByNormalizedNameReturnsNullWhenThereIsNone() {
        final FileProfileDataAccessObject dataAccess =
                new FileProfileDataAccessObject(tempDir.resolve("profiles.json").toString());

        assertNull(dataAccess.getByNormalizedName("home"));
    }

    @Test
    void replaceOverwritesAnExistingProfileAndPersistsIt() throws ProfileStorageException, IOException {
        final String path = tempDir.resolve("profiles.json").toString();
        final FileProfileDataAccessObject dataAccess = new FileProfileDataAccessObject(path);
        dataAccess.saveIfNameAvailable("home",
                new UserProfile("Home", List.of(new Intolerance("Dairy", List.of(new Ingredient("Milk"))))));

        final UserProfile edited = new UserProfile("Home",
                List.of(new Intolerance("Meat", List.of(new Ingredient("Beef")))));
        edited.exclude(new Ingredient("Beef"));
        assertTrue(dataAccess.replace("home", edited));

        final UserProfile reloaded = new FileProfileDataAccessObject(path).getByNormalizedName("home");
        assertTrue(reloaded.isExcluded(new Ingredient("Beef")));
        assertFalse(reloaded.contains(new Ingredient("Milk")));
    }

    @Test
    void replaceReturnsFalseForAnUnknownName() throws ProfileStorageException {
        final FileProfileDataAccessObject dataAccess =
                new FileProfileDataAccessObject(tempDir.resolve("profiles.json").toString());

        assertFalse(dataAccess.replace("nobody", new UserProfile("Nobody", List.of())));
    }

    @Test
    void deleteIfExistsRemovesAProfileAndPersistsTheRemoval() throws ProfileStorageException {
        final String path = tempDir.resolve("profiles.json").toString();
        final FileProfileDataAccessObject dataAccess = new FileProfileDataAccessObject(path);
        dataAccess.saveIfNameAvailable("home", new UserProfile("Home", List.of()));

        assertTrue(dataAccess.deleteIfExists("home"));
        assertNull(new FileProfileDataAccessObject(path).getByNormalizedName("home"));
    }

    @Test
    void deleteIfExistsReturnsFalseForAnUnknownName() throws ProfileStorageException {
        final FileProfileDataAccessObject dataAccess =
                new FileProfileDataAccessObject(tempDir.resolve("profiles.json").toString());

        assertFalse(dataAccess.deleteIfExists("nobody"));
    }

    @Test
    void listProfileNamesReturnsSavedDisplayNamesAfterCreateAndDelete() throws ProfileStorageException {
        final FileProfileDataAccessObject dataAccess =
                new FileProfileDataAccessObject(tempDir.resolve("profiles.json").toString());
        dataAccess.saveIfNameAvailable("home", new UserProfile("Home", List.of()));
        dataAccess.saveIfNameAvailable("work", new UserProfile("Work", List.of()));
        dataAccess.deleteIfExists("home");

        assertEquals(List.of("Work"), dataAccess.listProfileNames());
    }
}
