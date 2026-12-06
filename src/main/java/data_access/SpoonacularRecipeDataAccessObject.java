package data_access;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.json.JSONException;
import org.json.JSONObject;

import entity.Ingredient;
import entity.Recipe;
import use_case.find_recipes.FindRecipesDataAccessInterface;
import use_case.find_recipes.RecipeDetails;
import use_case.find_recipes.RecipeFilter;
import use_case.find_recipes.RecipeSearchException;
import use_case.find_recipes.RecipeSearchResult;
import use_case.view_recipe.ViewRecipeDataAccessInterface;

/**
 * DAO that finds recipes through the Spoonacular API, using the existing
 * {@link ApiCall} (use case 2) unchanged. It remembers the recipes it found, so opening
 * one doesn't call the API again.
 *
 * <p>ApiCall returns one batch of recipes per search (fewest missing ingredients first) and
 * can't page. So a search makes the call once and keeps the whole batch, and every page is
 * a slice of it: scrolling costs no API quota (issue #33). Searching again with the same
 * ingredients and cuisine reuses the batch too. ApiCall takes a cuisine but no dish type, so
 * the dish type is ignored, and picking one doesn't call the API again.</p>
 *
 * <p>Each page is requested with the offset and count the use case asks for. A dish type
 * or cuisine is added only when the filter has one. A repeated request for the same page
 * is served from memory.</p>
 */
public class SpoonacularRecipeDataAccessObject implements FindRecipesDataAccessInterface,
        ViewRecipeDataAccessInterface {

    private static final String ENDPOINT = "https://api.spoonacular.com/recipes/complexSearch";
    private static final String API_KEY = "ef317ad166c340508461a050a03dc40e";

    private final HttpClient client = HttpClient.newHttpClient();
    private final SpoonacularRecipeParser parser = new SpoonacularRecipeParser();

    // Searches run on a background thread and recipes are opened on the Swing thread.
    private final Map<Integer, Recipe> found = new ConcurrentHashMap<>();

    /**
     * Fetches one batch of recipes for some ingredients and a cuisine (null for any).
     */
    interface RecipeSource {
        List<Recipe> search(List<Ingredient> ingredients, String cuisine);
    }

    private final RecipeSource source;

    // The last search's whole batch, and what it was searched with, for serving later pages.
    private List<Recipe> batch = new ArrayList<>();
    private int batchTotal;
    private String batchKey;

    /**
     * Finds recipes with Spoonacular, through {@link ApiCall}.
     */
    public SpoonacularRecipeDataAccessObject() {
        this((ingredients, cuisine) -> ApiCall.MakeAPICall(ingredients, null, null, cuisine, 0));
    }

    /**
     * Finds recipes from the given source; tests pass a fake so they don't use the API.
     * @param source where batches of recipes come from
     */
    SpoonacularRecipeDataAccessObject(RecipeSource source) {
        this.source = source;
    }

    @Override
    public synchronized RecipeSearchResult findRecipes(List<Ingredient> ingredients, RecipeFilter filter,
                                                       int offset, int count) throws RecipeSearchException {
        final String cuisine = filter == null ? null : filter.getCuisine();
        final String key = searchKey(ingredients, cuisine);
        // Only different ingredients or a different cuisine call the API; every page is a slice.
        if (!key.equals(batchKey)) {
            batch = search(ingredients, cuisine);
            batchKey = key;
        }
        return new RecipeSearchResult(new ArrayList<>(batch), batchTotal);
    }

    private List<Recipe> search(List<Ingredient> ingredients, RecipeFilter filter, int offset, int count)
            throws RecipeSearchException {
        if (ingredients == null || ingredients.isEmpty()) {
            batchTotal = 0;
            return new ArrayList<>();
        }
        final HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildUrl(ingredients, filter, offset, count)))
                .GET()
                .build();
        try {
            final List<Recipe> recipes = source.search(ingredients, cuisine);
            for (Recipe recipe : recipes) {
                found.put(recipe.getId(), recipe);
            }
            return new ArrayList<>(recipes);
        }
        catch (JSONException | IOException ex) {
            throw new RecipeSearchException(
                    "Couldn't load recipes. Check your connection, or try again later.", ex);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RecipeSearchException(
                    "Couldn't load recipes. Check your connection, or try again later.", ex);
        }
    }

    private String buildUrl(List<Ingredient> ingredients, RecipeFilter filter, int offset, int count) {
        final List<String> names = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            names.add(encode(ingredient.getName()));
        }
        final StringBuilder url = new StringBuilder(ENDPOINT);
        url.append("?includeIngredients=").append(String.join(",", names));
        appendIfPresent(url, "type", filter.getDishType());
        appendIfPresent(url, "cuisine", filter.getCuisine());
        url.append("&addRecipeInformation=true")
                .append("&addRecipeInstructions=true")
                .append("&instructionsRequired=true")
                .append("&fillIngredients=true")
                .append("&sort=min-missing-ingredients")
                .append("&ignorePantry=true")
                .append("&offset=").append(offset)
                .append("&number=").append(count)
                .append("&apiKey=").append(encode(API_KEY));
        return url.toString();
    }

    private static void appendIfPresent(StringBuilder url, String parameter, String value) {
        if (value != null && !value.isBlank()) {
            url.append('&').append(parameter).append('=').append(encode(value));
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /**
     * Identifies a search by its ingredients (in any order or case), dish type, and cuisine.
     */
    private static String searchKey(List<Ingredient> ingredients, RecipeFilter filter) {
        final List<String> names = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            names.add(ingredient.getName().trim().toLowerCase(Locale.ROOT));
        }
        names.sort(null);
        return String.join(",", names) + "|" + keyPart(filter.getDishType()) + "|" + keyPart(filter.getCuisine());
    }

    private static String keyPart(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    @Override
    public Recipe getRecipe(int recipeId) {
        return found.get(recipeId);
    }

    @Override
    public RecipeDetails getDetails(int recipeId) {
        return null;
    }
}