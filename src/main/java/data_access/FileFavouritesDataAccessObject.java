package data_access;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.FavouriteList;
import use_case.add_favourite.AddFavouriteDataAccessInterface;
import use_case.favourites.FavouriteRecipeData;
import use_case.favourites.FavouritesStorageException;
import use_case.load_favourites.LoadFavouritesDataAccessInterface;
import use_case.remove_favourite.RemoveFavouriteDataAccessInterface;

/**
 * Saves the favourites to a JSON file, so they are still there the next time the app opens.
 *
 * <p>The file looks like {@code {"favourites": [{"id": 1, "name": "Pancakes", "imageUrl": "..."}]}},
 * with the recipes in the order they were added.</p>
 */
public final class FileFavouritesDataAccessObject implements LoadFavouritesDataAccessInterface,
                                                             AddFavouriteDataAccessInterface,
                                                             RemoveFavouriteDataAccessInterface {
    private static final String FAVOURITES = "favourites";
    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String IMAGE_URL = "imageUrl";
    private static final int INDENT = 2;

    private final File favouritesFile;
    private FavouriteList favourites = new FavouriteList();
    private final Map<Integer, FavouriteRecipeData> details = new HashMap<>();

    public FileFavouritesDataAccessObject(String favouritesPath) {
        favouritesFile = new File(favouritesPath);
        // File.length() returns 0 for both a missing file and an empty file.
        if (favouritesFile.length() > 0) {
            readFavourites();
        }
    }

    @Override
    public FavouriteList getFavouriteList() {
        return favourites;
    }

    @Override
    public void saveRecipeDetails(FavouriteRecipeData recipe) {
        details.put(recipe.getId(), recipe);
    }

    @Override
    public void save(FavouriteList userFavourites) throws FavouritesStorageException {
        final JSONArray entries = new JSONArray();
        for (FavouriteRecipeData recipe : detailsFor(userFavourites)) {
            final JSONObject entry = new JSONObject();
            entry.put(ID, recipe.getId());
            entry.put(NAME, recipe.getName());
            entry.put(IMAGE_URL, recipe.getImageUrl());
            entries.put(entry);
        }
        final JSONObject json = new JSONObject();
        json.put(FAVOURITES, entries);
        try {
            Files.writeString(favouritesFile.toPath(), json.toString(INDENT), StandardCharsets.UTF_8);
        }
        catch (IOException ex) {
            throw new FavouritesStorageException("Failed to save favourites", ex);
        }
        // Only forget the details of removed recipes once the write has worked.
        this.favourites = userFavourites;
        details.keySet().retainAll(userFavourites.getRecipeIds());
    }

    @Override
    public List<FavouriteRecipeData> getFavourites() {
        return detailsFor(favourites);
    }

    // The details of each recipe in the list, in list order. Ids with no details can't be shown, so are left out.
    private List<FavouriteRecipeData> detailsFor(FavouriteList list) {
        final List<FavouriteRecipeData> result = new ArrayList<>();
        for (int recipeId : list.getRecipeIds()) {
            final FavouriteRecipeData recipe = details.get(recipeId);
            if (recipe != null) {
                result.add(recipe);
            }
        }
        return result;
    }

    // The constructor uses this to load the saved favourites.
    private void readFavourites() {
        final JSONObject json;
        try {
            json = new JSONObject(Files.readString(favouritesFile.toPath(), StandardCharsets.UTF_8));
        }
        catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        final JSONArray entries = json.optJSONArray(FAVOURITES);
        if (entries == null) {
            return;
        }
        for (int i = 0; i < entries.length(); i++) {
            final JSONObject entry = entries.optJSONObject(i);
            // Skip entries that are broken, e.g. after editing favourites.json by hand.
            if (entry == null) {
                continue;
            }
            final int recipeId = entry.optInt(ID, -1);
            final String name = entry.optString(NAME, "");
            if (recipeId > 0 && !name.isBlank() && favourites.addRecipeId(recipeId)) {
                details.put(recipeId, new FavouriteRecipeData(recipeId, name, entry.optString(IMAGE_URL, "")));
            }
        }
    }
}
