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
 * DAO that finds recipes through the Spoonacular API. It remembers the recipes it found,
 * so opening one does not call the API again.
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

    // The last page requested, and what it was searched with, so that page is not fetched again.
    private List<Recipe> batch = new ArrayList<>();
    private int batchTotal;
    private String batchKey;

    @Override
    public synchronized RecipeSearchResult findRecipes(List<Ingredient> ingredients, RecipeFilter filter,
                                                       int offset, int count) throws RecipeSearchException {
        final RecipeFilter applied = filter == null ? RecipeFilter.NONE : filter;
        final int safeOffset = Math.max(0, offset);
        final int safeCount = Math.max(1, count);
        final String key = searchKey(ingredients, applied) + "|" + safeOffset + "|" + safeCount;
        if (!key.equals(batchKey)) {
            batch = search(ingredients, applied, safeOffset, safeCount);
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
            final HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RecipeSearchException(
                        "Couldn't load recipes. Check your connection, or try again later.",
                        new IOException("Recipe service returned status " + response.statusCode()));
            }

            final String body = response.body();
            final List<Recipe> recipes = parser.parse(body);
            final JSONObject root = new JSONObject(body);
            batchTotal = root.has("totalResults") ? root.getInt("totalResults") : offset + recipes.size();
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