package data_access;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.Ingredient;
import entity.Intolerance;
import use_case.profile_shared.IntoleranceCatalogue;

/**
 * Loads intolerance categories from the JSON file bundled with the app.
 *
 * <p>The categories and ingredients in {@code restrictions.json} are temporary.
 * Use case 2 will match them to the Spoonacular ingredient list.</p>
 */
public class FileIntoleranceCatalogue implements IntoleranceCatalogue {

    private final List<Intolerance> intolerances = new ArrayList<>();

    /**
     * Loads the catalogue at startup and keeps the list for later requests.
     * @param catalogueResource classpath path of the catalogue, e.g. "/restrictions.json"
     * @throws RuntimeException if the resource is missing or invalid
     */
    public FileIntoleranceCatalogue(String catalogueResource) {
        final JSONObject catalogue = readResource(catalogueResource);
        // Read the "intolerances" array.
        // The "presets" array is left over from the old diet feature.
        final JSONArray intoleranceArray = catalogue.getJSONArray("intolerances");
        for (int i = 0; i < intoleranceArray.length(); i++) {
            final JSONObject intolerance = intoleranceArray.getJSONObject(i);
            final JSONArray ingredientArray = intolerance.getJSONArray("ingredients");
            final List<Ingredient> ingredients = new ArrayList<>();
            for (int j = 0; j < ingredientArray.length(); j++) {
                ingredients.add(new Ingredient(ingredientArray.getString(j)));
            }
            intolerances.add(new Intolerance(intolerance.getString("name"), ingredients));
        }
    }

    @Override
    public List<Intolerance> getAvailableIntolerances() {
        return intolerances;
    }

    // A missing or malformed classpath file throws a RuntimeException.
    // The catalogue is bundled with the app, so this failure points to its setup.
    private static JSONObject readResource(String resource) {
        try (InputStream in = FileIntoleranceCatalogue.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new RuntimeException("Missing resource: " + resource);
            }
            return new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
        catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }
}
