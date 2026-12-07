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

import entity.Ingredient;
import entity.Recipe;
import use_case.find_recipes.FindRecipesDataAccessInterface;
import use_case.find_recipes.RecipeDetails;
import use_case.find_recipes.RecipeFilter;
import use_case.find_recipes.RecipeSearchException;
import use_case.find_recipes.RecipeSearchResult;
import use_case.view_recipe.ViewRecipeDataAccessInterface;

/**
 * DAO that finds recipes through the Spoonacular API. It remembers the recipes it found, with
 * their details (ingredient amounts, scores, times, servings, summary), so opening one does
 * not call the API again.
 *
 * <p>A search makes one call for a batch of {@link #BATCH_SIZE} recipes (fewest missing
 * ingredients first) and keeps it, and every page is a slice of it: scrolling costs no API
 * quota (issue #33). Searching again with the same ingredients, dish type and cuisine reuses
 * the batch too. A dish type or cuisine is sent only when the filter has one.</p>
 */
public class SpoonacularRecipeDataAccessObject implements FindRecipesDataAccessInterface,
        ViewRecipeDataAccessInterface {

    /**
     * How many recipes one search fetches. Spoonacular charges points per recipe returned,
     * and the free plan allows 50 points a day, so this is kept small.
     */
    public static final int BATCH_SIZE = 20;

    private static final String ENDPOINT = "https://api.spoonacular.com/recipes/complexSearch";
    private static final String API_KEY = "ef317ad166c340508461a050a03dc40e";
    private static final String LOAD_FAILED = "Couldn't load recipes. Check your connection, or try again later.";

    /**
     * Fetches one batch of recipes for some ingredients and a filter.
     */
    interface RecipeSource {
        SpoonacularRecipeParser.Batch search(List<Ingredient> ingredients, RecipeFilter filter)
                throws RecipeSearchException;
    }

    private final RecipeSource source;

    // Searches run on a background thread and recipes are opened on the Swing thread.
    private final Map<Integer, Recipe> found = new ConcurrentHashMap<>();
    private final Map<Integer, RecipeDetails> foundDetails = new ConcurrentHashMap<>();

    // The last search's whole batch, and what it was searched with, for serving later pages.
    private List<Recipe> batch = new ArrayList<>();
    private String batchKey;

    /**
     * Finds recipes with the Spoonacular API.
     */
    public SpoonacularRecipeDataAccessObject() {
        this(new SpoonacularSource());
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
        final RecipeFilter applied = filter == null ? RecipeFilter.NONE : filter;
        if (ingredients == null || ingredients.isEmpty()) {
            return new RecipeSearchResult(new ArrayList<>(), 0);
        }
        final String key = searchKey(ingredients, applied);
        // Only a different pantry or filter calls the API; every page is a slice.
        if (!key.equals(batchKey)) {
            batch = search(ingredients, applied);
            batchKey = key;
        }
        final int from = Math.min(Math.max(0, offset), batch.size());
        final int to = Math.min(from + Math.max(0, count), batch.size());
        return new RecipeSearchResult(new ArrayList<>(batch.subList(from, to)), batch.size(), foundDetails);
    }

    private List<Recipe> search(List<Ingredient> ingredients, RecipeFilter filter) throws RecipeSearchException {
        try {
            final SpoonacularRecipeParser.Batch result = source.search(ingredients, filter);
            for (Recipe recipe : result.getRecipes()) {
                found.put(recipe.getId(), recipe);
            }
            foundDetails.putAll(result.getDetailsById());
            return new ArrayList<>(result.getRecipes());
        }
        catch (RuntimeException ex) {
            // Unexpected replies (e.g. JSON the parser can't read) surface here.
            throw new RecipeSearchException(LOAD_FAILED, ex);
        }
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
        return foundDetails.get(recipeId);
    }

    /**
     * Fetches a batch from the Spoonacular complexSearch endpoint.
     */
    private static final class SpoonacularSource implements RecipeSource {

        private final HttpClient client = HttpClient.newHttpClient();
        private final SpoonacularRecipeParser parser = new SpoonacularRecipeParser();

        @Override
        public SpoonacularRecipeParser.Batch search(List<Ingredient> ingredients, RecipeFilter filter)
                throws RecipeSearchException {
            final HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(buildUrl(ingredients, filter)))
                    .GET()
                    .build();
            try {
                final HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 200) {
                    // e.g. 402 once the daily points limit is reached.
                    throw new RecipeSearchException(LOAD_FAILED,
                            new IOException("Recipe service returned status " + response.statusCode()
                                    + ": " + response.body()));
                }
                return parser.parseBatch(response.body());
            }
            catch (IOException ex) {
                throw new RecipeSearchException(LOAD_FAILED, ex);
            }
            catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new RecipeSearchException(LOAD_FAILED, ex);
            }
        }

        private static String buildUrl(List<Ingredient> ingredients, RecipeFilter filter) {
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
                    .append("&number=").append(BATCH_SIZE)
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
    }
}
