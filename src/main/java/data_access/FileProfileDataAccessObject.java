package data_access;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.Ingredient;
import entity.Intolerance;
import entity.UserProfile;
import use_case.create_profile.CreateProfileDataAccessInterface;
import use_case.delete_profile.DeleteProfileDataAccessInterface;
import use_case.edit_profile.EditProfileDataAccessInterface;
import use_case.list_profiles.ListProfilesDataAccessInterface;
import use_case.profile_shared.ProfileStorageException;

/**
 * Stores profiles in one JSON object keyed by lowercase name. Each entry holds
 * the display name and intolerance categories. Name lookups use the in-memory map.
 *
 * <p>The create, edit, delete and list use cases each access this DAO through
 * their own interface.</p>
 */
public class FileProfileDataAccessObject implements CreateProfileDataAccessInterface,
                                                     EditProfileDataAccessInterface,
                                                     DeleteProfileDataAccessInterface,
                                                     ListProfilesDataAccessInterface {

    private final File profilesFile;
    private final Map<String, UserProfile> profiles = new LinkedHashMap<>();

    /**
     * Reads any profiles already saved at this path.
     * @param profilesPath path of the file profiles are saved to
     * @throws RuntimeException if an existing file can't be read
     */
    public FileProfileDataAccessObject(String profilesPath) {
        profilesFile = new File(profilesPath);
        // File.length() returns 0 for both a missing file and an empty file.
        if (profilesFile.length() > 0) {
            readProfiles();
        }
    }

    @Override
    public boolean saveIfNameAvailable(String normalizedName, UserProfile profile) throws ProfileStorageException {
        // Leave storage alone if the name is taken.
        if (profiles.containsKey(normalizedName)) {
            return false;
        }
        // Add the profile to the map before writing it to disk.
        profiles.put(normalizedName, profile);
        try {
            writeProfiles();
        }
        catch (IOException ex) {
            // Remove the new entry if the write fails.
            profiles.remove(normalizedName);
            throw new ProfileStorageException("Failed to save profile", ex);
        }
        return true;
    }

    @Override
    public UserProfile getByNormalizedName(String normalizedName) {
        return profiles.get(normalizedName);
    }

    @Override
    public boolean replace(String normalizedName, UserProfile profile) throws ProfileStorageException {
        if (!profiles.containsKey(normalizedName)) {
            return false;
        }
        final UserProfile previous = profiles.put(normalizedName, profile);
        try {
            writeProfiles();
        }
        catch (IOException ex) {
            // Put the original entry back if the write fails.
            profiles.put(normalizedName, previous);
            throw new ProfileStorageException("Failed to save profile", ex);
        }
        return true;
    }

    @Override
    public List<String> listProfileNames() {
        final List<String> names = new ArrayList<>();
        for (UserProfile profile : profiles.values()) {
            names.add(profile.getName());
        }
        return names;
    }

    @Override
    public boolean deleteIfExists(String normalizedName) throws ProfileStorageException {
        if (!profiles.containsKey(normalizedName)) {
            return false;
        }
        final UserProfile removed = profiles.remove(normalizedName);
        try {
            writeProfiles();
        }
        catch (IOException ex) {
            // Restore the deleted entry if the write fails.
            profiles.put(normalizedName, removed);
            throw new ProfileStorageException("Failed to delete profile", ex);
        }
        return true;
    }

    // The constructor uses this to populate the map from disk.
    private void readProfiles() {
        final JSONObject json;
        try {
            json = new JSONObject(Files.readString(profilesFile.toPath(), StandardCharsets.UTF_8));
        }
        catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        for (String normalizedName : json.keySet()) {
            profiles.put(normalizedName, toProfile(json.getJSONObject(normalizedName)));
        }
    }

    // Write the whole map with two-space indentation.
    private void writeProfiles() throws IOException {
        final JSONObject json = new JSONObject();
        for (Map.Entry<String, UserProfile> entry : profiles.entrySet()) {
            json.put(entry.getKey(), toJson(entry.getValue()));
        }
        Files.writeString(profilesFile.toPath(), json.toString(2), StandardCharsets.UTF_8);
    }

    // Store the profile name and an array of intolerance categories.
    // Each category has a name and a list of ingredient names.
    private static JSONObject toJson(UserProfile profile) {
        final JSONObject json = new JSONObject();
        json.put("name", profile.getName());
        final JSONArray intolerances = new JSONArray();
        for (Intolerance intolerance : profile.getIntolerances()) {
            final JSONObject category = new JSONObject();
            category.put("name", intolerance.getName());
            final JSONArray ingredients = new JSONArray();
            for (Ingredient ingredient : intolerance.getIngredients()) {
                ingredients.put(ingredient.getName());
            }
            category.put("ingredients", ingredients);
            intolerances.put(category);
        }
        json.put("intolerances", intolerances);
        return json;
    }

    // Restore the excluded ingredients from the saved categories.
    // The interactors exclude every ingredient in those categories when saving.
    private static UserProfile toProfile(JSONObject json) {
        final List<Intolerance> intolerances = new ArrayList<>();
        final JSONArray intoleranceArray = json.getJSONArray("intolerances");
        for (int i = 0; i < intoleranceArray.length(); i++) {
            final JSONObject category = intoleranceArray.getJSONObject(i);
            final JSONArray ingredientArray = category.getJSONArray("ingredients");
            final List<Ingredient> ingredients = new ArrayList<>();
            for (int j = 0; j < ingredientArray.length(); j++) {
                ingredients.add(new Ingredient(ingredientArray.getString(j)));
            }
            intolerances.add(new Intolerance(category.getString("name"), ingredients));
        }
        final UserProfile profile = new UserProfile(json.getString("name"), intolerances);
        for (Intolerance intolerance : intolerances) {
            for (Ingredient ingredient : intolerance.getIngredients()) {
                profile.exclude(ingredient);
            }
        }
        return profile;
    }
}
