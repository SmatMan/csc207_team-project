package data_access;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.Ingredient;
import entity.Recipe;
import use_case.find_recipes.IngredientLine;
import use_case.find_recipes.RecipeDetails;

/**
 * Turns a Spoonacular complexSearch JSON body into recipes, and the extra details shown on
 * cards and the recipe screen (ingredient amounts, scores, times, servings, summary, source).
 * A row with a missing id, a blank title, or a blank ingredient name is skipped.
 */
public class SpoonacularRecipeParser {

    /**
     * The recipes in one reply, and each one's details by recipe id.
     */
    public static final class Batch {
        private final List<Recipe> recipes;
        private final Map<Integer, RecipeDetails> detailsById;

        /**
         * Creates a batch.
         * @param recipes the recipes, in the order the service sent them
         * @param detailsById each recipe's details, keyed by recipe id
         */
        public Batch(List<Recipe> recipes, Map<Integer, RecipeDetails> detailsById) {
            this.recipes = Collections.unmodifiableList(new ArrayList<>(recipes));
            this.detailsById = Collections.unmodifiableMap(new HashMap<>(detailsById));
        }

        public List<Recipe> getRecipes() {
            return recipes;
        }

        public Map<Integer, RecipeDetails> getDetailsById() {
            return detailsById;
        }
    }

    /**
     * Parses the response body.
     * @param json the raw JSON text
     * @return the recipes that could be read; empty when there is no "results" array
     */
    public List<Recipe> parse(String json) {
        return parseBatch(json).getRecipes();
    }

    /**
     * Parses the response body into recipes and their details.
     * @param json the raw JSON text
     * @return the recipes that could be read, with their details; empty when there is no "results" array
     */
    public Batch parseBatch(String json) {
        final JSONObject root = new JSONObject(json);
        final JSONArray results = root.optJSONArray("results");
        final List<Recipe> recipes = new ArrayList<>();
        final Map<Integer, RecipeDetails> details = new HashMap<>();
        if (results != null) {
            for (int i = 0; i < results.length(); i++) {
                final JSONObject recipeJson = results.getJSONObject(i);
                final Recipe recipe = parseRecipe(recipeJson);
                if (recipe != null) {
                    recipes.add(recipe);
                    details.put(recipe.getId(), parseDetails(recipeJson, recipe));
                }
            }
        }
        return new Batch(recipes, details);
    }

    /**
     * The details Spoonacular sends with a recipe when asked for its information and its
     * used and missed ingredients.
     */
    private static RecipeDetails parseDetails(JSONObject recipeJson, Recipe recipe) {
        return RecipeDetails.builder()
                .score(optPositiveDouble(recipeJson, "spoonacularScore"))
                .healthScore(optPositiveDouble(recipeJson, "healthScore"))
                .likes(optPositiveInt(recipeJson, "aggregateLikes"))
                .readyInMinutes(optPositiveInt(recipeJson, "readyInMinutes"))
                .preparationMinutes(optPositiveInt(recipeJson, "preparationMinutes"))
                .servings(optPositiveInt(recipeJson, "servings"))
                .diets(recipe.getDiets())
                .summaryHtml(recipeJson.optString("summary", ""))
                .steps(recipe.getInstructions())
                .usedLines(parseLines(recipeJson.optJSONArray("usedIngredients")))
                .missedLines(parseLines(recipeJson.optJSONArray("missedIngredients")))
                .source(recipeJson.optString("sourceName", ""), recipeJson.optString("sourceUrl", ""))
                .build();
    }

    /**
     * Each ingredient with its amount and unit, e.g. "flour", 1.5, "cups", "1 1/2 cups flour".
     */
    private static List<IngredientLine> parseLines(JSONArray array) {
        final List<IngredientLine> lines = new ArrayList<>();
        if (array == null) {
            return lines;
        }
        for (int i = 0; i < array.length(); i++) {
            final JSONObject line = array.getJSONObject(i);
            final String name = line.optString("name", "").trim();
            if (!name.isEmpty()) {
                lines.add(new IngredientLine(name, optPositiveDouble(line, "amount"),
                        line.optString("unit", "").trim(), line.optString("original", "").trim()));
            }
        }
        return lines;
    }

    // Spoonacular sends 0 or -1 for unknown numbers (e.g. preparationMinutes); treat those as unknown.
    private static Double optPositiveDouble(JSONObject json, String key) {
        final double value = json.optDouble(key, Double.NaN);
        return Double.isNaN(value) || value <= 0 ? null : value;
    }

    private static Integer optPositiveInt(JSONObject json, String key) {
        final int value = json.optInt(key, 0);
        return value <= 0 ? null : value;
    }

    private Recipe parseRecipe(JSONObject recipeJson) {
        final int id = recipeJson.optInt("id", -1);
        final String title = recipeJson.optString("title", "").trim();
        if (id <= 0 || title.isEmpty()) {
            return null;
        }
        try {
            return new Recipe(id, title,
                    recipeJson.optString("image", ""),
                    recipeJson.optInt("readyInMinutes", 0),
                    parseDiets(recipeJson.optJSONArray("diets")),
                    parseIngredients(recipeJson.optJSONArray("extendedIngredients")),
                    parseIngredients(recipeJson.optJSONArray("missedIngredients")),
                    parseIngredients(recipeJson.optJSONArray("usedIngredients")),
                    parseInstructions(recipeJson));
        }
        catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static List<String> parseDiets(JSONArray diets) {
        final List<String> names = new ArrayList<>();
        if (diets == null) {
            return names;
        }
        for (int i = 0; i < diets.length(); i++) {
            names.add(diets.getString(i));
        }
        return names;
    }

    private static List<Ingredient> parseIngredients(JSONArray array) {
        final List<Ingredient> ingredients = new ArrayList<>();
        if (array == null) {
            return ingredients;
        }
        for (int i = 0; i < array.length(); i++) {
            final String name = array.getJSONObject(i).optString("name", "").trim();
            if (!name.isEmpty()) {
                ingredients.add(new Ingredient(name));
            }
        }
        return ingredients;
    }

    private static List<String> parseInstructions(JSONObject recipeJson) {
        final List<String> steps = new ArrayList<>();
        final JSONArray analyzed = recipeJson.optJSONArray("analyzedInstructions");
        if (analyzed == null) {
            return steps;
        }
        for (int i = 0; i < analyzed.length(); i++) {
            final JSONArray stepArray = analyzed.getJSONObject(i).optJSONArray("steps");
            if (stepArray == null) {
                continue;
            }
            for (int j = 0; j < stepArray.length(); j++) {
                final String text = stepArray.getJSONObject(j).optString("step", "").trim();
                if (!text.isEmpty()) {
                    steps.add(text);
                }
            }
        }
        return steps;
    }
}