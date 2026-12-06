package data_access;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.Ingredient;
import entity.Pantry;
import use_case.add_ingredient.AddIngredientDataAccessInterface;
import use_case.load_pantry.LoadPantryDataAccessInterface;
import use_case.prioritize_expiring.ExpiringIngredientsDataAccessInterface;
import use_case.remove_ingredient.RemoveIngredientDataAccessInterface;
import use_case.set_expiring.SetExpiringDataAccessInterface;

/**
 * DAO for the user's pantry, saved to a JSON file as a list of ingredient
 * names plus a list of the names marked as expiring soon:
 * {@code {"ingredients": ["Rice", "Milk"], "expiring": ["Milk"]}}.
 * Files saved before expiring marks existed have no "expiring" key and load
 * with no marks.
 */
public final class FilePantryDataAccessObject
        implements LoadPantryDataAccessInterface,
                   AddIngredientDataAccessInterface,
                   RemoveIngredientDataAccessInterface,
                   SetExpiringDataAccessInterface,
                   ExpiringIngredientsDataAccessInterface {

    /** JSON key for the ingredient names. */
    private static final String INGREDIENTS = "ingredients";
    /** JSON key for the expiring ingredient names. */
    private static final String EXPIRING = "expiring";
    /** Spaces per indent level in the saved file. */
    private static final int INDENT = 2;

    /** The file the pantry is saved to. */
    private final File pantryFile;
    /** The pantry as last loaded or saved. */
    private Pantry pantry;

    /**
     * Construct this DAO from the user's saved pantry, if any.
     * @param pantryPath path of the file the user's pantry is saved to
     * @throws RuntimeException if the saved pantry can't be read
     */
    public FilePantryDataAccessObject(final String pantryPath) {
        pantryFile = new File(pantryPath);
        if (pantryFile.length() == 0) {
            pantry = new Pantry();
        } else {
            pantry = readPantry();
        }
    }

    @Override
    public Pantry getPantry() {
        return pantry;
    }

    @Override
    public List<String> getExpiringIngredientNames() {
        final List<String> names = new ArrayList<>();
        for (Ingredient ingredient : pantry.getExpiringIngredients()) {
            names.add(ingredient.getName());
        }
        return names;
    }

    @Override
    public void save(final Pantry userPantry) {
        this.pantry = userPantry;

        final JSONArray names = new JSONArray();
        for (Ingredient ingredient : userPantry.getIngredients()) {
            names.put(ingredient.getName());
        }
        final JSONArray expiringNames = new JSONArray();
        for (Ingredient ingredient : userPantry.getExpiringIngredients()) {
            expiringNames.put(ingredient.getName());
        }
        final JSONObject json = new JSONObject();
        json.put(INGREDIENTS, names);
        json.put(EXPIRING, expiringNames);
        try {
            Files.writeString(pantryFile.toPath(), json.toString(INDENT),
                    StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private Pantry readPantry() {
        final JSONObject json;
        try {
            json = new JSONObject(Files.readString(pantryFile.toPath(),
                    StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

        // A missing "expiring" key (an older pantry.json) means nothing is
        // marked.
        return new Pantry(readIngredients(json, INGREDIENTS),
                readIngredients(json, EXPIRING));
    }

    private static List<Ingredient> readIngredients(final JSONObject json,
                                                    final String key) {
        // Skip blank names, e.g. after editing pantry.json by hand.
        final List<Ingredient> ingredients = new ArrayList<>();
        for (Object name : json.optJSONArray(key, new JSONArray())) {
            if (!name.toString().isBlank()) {
                ingredients.add(new Ingredient(name.toString()));
            }
        }
        return ingredients;
    }
}
