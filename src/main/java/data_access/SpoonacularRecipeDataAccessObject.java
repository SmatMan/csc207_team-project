package data_access;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
 * <p>ApiCall's complexSearch returns one batch of recipes with their time, diets and
 * steps, which become each recipe's {@link RecipeDetails}. It takes a cuisine but no dish
 * type and no offset, so this ignores the dish type and only ever has a first page.
 * Spoonacular can also send the score, health score, servings, summary and ingredient
 * amounts; once ApiCall parses them, add them to {@link #details(Recipe)}.</p>
 */
public class SpoonacularRecipeDataAccessObject implements FindRecipesDataAccessInterface,
                                                          ViewRecipeDataAccessInterface {

    // Searches run on a background thread and recipes are opened on the Swing thread.
    private final Map<Integer, Recipe> found = new ConcurrentHashMap<>();
    private final Map<Integer, RecipeDetails> foundDetails = new ConcurrentHashMap<>();

    @Override
    public RecipeSearchResult findRecipes(List<Ingredient> ingredients, RecipeFilter filter, int offset, int count)
            throws RecipeSearchException {
        if (offset > 0) {
            // No later pages: report that everything has already been shown.
            return new RecipeSearchResult(new ArrayList<>(), offset);
        }
        final String cuisine = filter == null ? null : filter.getCuisine();
        try {
            final List<Recipe> recipes = ApiCall.MakeAPICall(ingredients, null, null, cuisine, 0);
            final Map<Integer, RecipeDetails> details = new HashMap<>();
            for (Recipe recipe : recipes) {
                found.put(recipe.getId(), recipe);
                final RecipeDetails recipeDetails = details(recipe);
                foundDetails.put(recipe.getId(), recipeDetails);
                details.put(recipe.getId(), recipeDetails);
            }
            return new RecipeSearchResult(recipes, recipes.size(), details);
        }
        catch (RuntimeException ex) {
            // Network failures and unexpected replies (e.g. the daily limit) both surface here.
            throw new RecipeSearchException(
                    "Couldn't load recipes. Check your connection, or try again later.", ex);
        }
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
