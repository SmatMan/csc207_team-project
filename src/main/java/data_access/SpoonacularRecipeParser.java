package data_access;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.Ingredient;
import entity.Recipe;

/**
 * Turns a Spoonacular complexSearch JSON body into recipes.
 * A row with a missing id, a blank title, or a blank ingredient name is skipped.
 */
public class SpoonacularRecipeParser {

    /**
     * Parses the response body.
     * @param json the raw JSON text
     * @return the recipes that could be read; empty when there is no "results" array
     */
    public List<Recipe> parse(String json) {
        final JSONObject root = new JSONObject(json);
        final JSONArray results = root.optJSONArray("results");
        final List<Recipe> recipes = new ArrayList<>();
        if (results == null) {
            return recipes;
        }
        for (int i = 0; i < results.length(); i++) {
            final Recipe recipe = parseRecipe(results.getJSONObject(i));
            if (recipe != null) {
                recipes.add(recipe);
            }
        }
        return recipes;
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