package data_access;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import entity.Ingredient;
import entity.Recipe;
import use_case.API.ApiCall;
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
 * can't page. So the first page of a search makes the call and keeps the whole batch, and
 * later pages are slices of it: scrolling costs no API quota (issue #33). ApiCall takes a
 * cuisine but no dish type, so the dish type is ignored.</p>
 *
 * <p>Each recipe's time, diets and steps become its {@link RecipeDetails}. Spoonacular can
 * also send the score, health score, servings, summary and ingredient amounts; once ApiCall
 * parses them, add them to {@link #details(Recipe)}.</p>
 */
public class SpoonacularRecipeDataAccessObject implements FindRecipesDataAccessInterface,
                                                          ViewRecipeDataAccessInterface {

    // Searches run on a background thread and recipes are opened on the Swing thread.
    private final Map<Integer, Recipe> found = new ConcurrentHashMap<>();
    private final Map<Integer, RecipeDetails> foundDetails = new ConcurrentHashMap<>();

    // The last search's whole batch, and what it was searched with, for serving later pages.
    private List<Recipe> batch = new ArrayList<>();
    private String batchKey;

    @Override
    public synchronized RecipeSearchResult findRecipes(List<Ingredient> ingredients, RecipeFilter filter,
                                                       int offset, int count) throws RecipeSearchException {
        final String cuisine = filter == null ? null : filter.getCuisine();
        final String key = searchKey(ingredients, cuisine);
        // A new search (or a later page of a search we no longer have) calls the API once.
        if (offset == 0 || !key.equals(batchKey)) {
            batch = search(ingredients, cuisine);
            batchKey = key;
        }
        final int from = Math.min(Math.max(0, offset), batch.size());
        final int to = Math.min(from + Math.max(0, count), batch.size());
        final List<Recipe> page = new ArrayList<>(batch.subList(from, to));
        final Map<Integer, RecipeDetails> details = new HashMap<>();
        for (Recipe recipe : page) {
            details.put(recipe.getId(), foundDetails.get(recipe.getId()));
        }
        return new RecipeSearchResult(page, batch.size(), details);
    }

    private List<Recipe> search(List<Ingredient> ingredients, String cuisine) throws RecipeSearchException {
        try {
            final List<Recipe> recipes = ApiCall.MakeAPICall(ingredients, null, null, cuisine, 0);
            for (Recipe recipe : recipes) {
                found.put(recipe.getId(), recipe);
                foundDetails.put(recipe.getId(), details(recipe));
            }
            return new ArrayList<>(recipes);
        }
        catch (RuntimeException ex) {
            // Network failures and unexpected replies (e.g. the daily limit) both surface here.
            throw new RecipeSearchException(
                    "Couldn't load recipes. Check your connection, or try again later.", ex);
        }
    }

    /**
     * Identifies a search by its ingredients (in any order or case) and cuisine.
     */
    private static String searchKey(List<Ingredient> ingredients, String cuisine) {
        final List<String> names = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            names.add(ingredient.getName().trim().toLowerCase(Locale.ROOT));
        }
        names.sort(null);
        return String.join(",", names) + "|" + (cuisine == null ? "" : cuisine.toLowerCase(Locale.ROOT));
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
     * The extra information ApiCall gives for a recipe: its time, diets and steps.
     */
    private static RecipeDetails details(Recipe recipe) {
        return RecipeDetails.builder()
                .readyInMinutes(recipe.getReadyInMinutes() > 0 ? recipe.getReadyInMinutes() : null)
                .diets(recipe.getDiets())
                .steps(recipe.getInstructions())
                .build();
    }
}
