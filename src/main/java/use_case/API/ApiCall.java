//This file is for the API call to our Spoonocular APi that will fetch recipes based on the ingredients that we have
package use_case.API;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import entity.Ingredient;
import entity.Intolerance;
import entity.Recipe;
import org.json.JSONArray;
import org.json.JSONObject;
import java.lang.StringBuilder;

public class ApiCall {

    public static ArrayList<Recipe> MakeAPICall(List<Ingredient> ingredients,
                                                String diet,
                                                List<Intolerance> intolerances,
                                                String cuisine,
                                                int maxReadyTime) {

        if (ingredients == null || ingredients.isEmpty()) {
            return new ArrayList<>();
        }

        //Create a string of included ingredients to pass into the API call
        List<String> names = new ArrayList<>();
        for (Ingredient item : ingredients) {
            names.add(item.getName());
        }

        StringBuilder url = new StringBuilder("https://api.spoonacular.com/recipes/complexSearch");
        url.append("?includeIngredients=").append(enc(String.join(",", names)));

        if (diet != null && !diet.isBlank()) {
            url.append("&diet=").append(enc(diet));
        }
        if (intolerances != null && !intolerances.isEmpty()) {
            url.append("&intolerances=");
            for (int i = 0; i < intolerances.size(); i++) {
                if (i > 0) {
                    url.append(",");
                }
                url.append(enc(intolerances.get(i).getName()));
            }
        }
        if (cuisine != null && !cuisine.isBlank()) {
            url.append("&cuisine=").append(enc(cuisine));
        }
        if (maxReadyTime > 0) {
            url.append("&maxReadyTime=").append(maxReadyTime);
        }

        // Parameters that are always sent. Spoonacular returns an empty "results" list when
        // fillIngredients is combined with includeIngredients under the default sort, so sort by
        // the most pantry ingredients used (which is also the order the app wants).
        url.append("&sort=max-used-ingredients")
                .append("&addRecipeInformation=true")
                .append("&addRecipeInstructions=true")
                .append("&instructionsRequired=true")
                .append("&fillIngredients=true")
                .append("&apiKey=").append("0a7b9f34c331474f9b21c68ac8692cb5");

        //Call the APi and then pass into the parser
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url.toString()))
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("API returned status " + response.statusCode()
                        + ": " + response.body());
            }

            return ParseAPICall(response);

        }  catch (IOException | InterruptedException e) {
            throw new RuntimeException("API call failed", e);
        }
    }

    public static ArrayList<Recipe> ParseAPICall(HttpResponse<String> response) {
        JSONObject root = new JSONObject(response.body());
        JSONArray recipes = root.optJSONArray("results");
        ArrayList<Recipe> recipeArray = new ArrayList<>();
        if (recipes == null) {
            return recipeArray;
        }

        for (int i = 0; i < recipes.length(); i++) {
            JSONObject recipeJSON = recipes.getJSONObject(i);

            int id = recipeJSON.getInt("id");
            String title = recipeJSON.getString("title");
            String image = recipeJSON.optString("image", "");
            int readyInMinutes = recipeJSON.optInt("readyInMinutes", 0);

            List<String> diet = new ArrayList<>();
            JSONArray dietArray = recipeJSON.optJSONArray("diets");
            if (dietArray != null) {
                for (int j = 0; j < dietArray.length(); j++) {
                    diet.add(dietArray.getString(j));
                }
            }

            // Full ingredient list
            ArrayList<Ingredient> ingredients = parseIngredients(
                    recipeJSON.optJSONArray("extendedIngredients"));

            // Ingredients you need to buy
            ArrayList<Ingredient> missed = parseIngredients(
                    recipeJSON.optJSONArray("missedIngredients"));

            // Ingredients you already have
            ArrayList<Ingredient> used = parseIngredients(
                    recipeJSON.optJSONArray("usedIngredients"));

            // Instructions for how to cook
            ArrayList<String> instructions = parseInstructions(recipeJSON);

            recipeArray.add(new Recipe(id, title, image, readyInMinutes, diet,
                    ingredients, missed, used, instructions));
        }

        return recipeArray;
    }

    //Gets the ingredeints for the recipe
    private static ArrayList<Ingredient> parseIngredients(JSONArray array) {
        ArrayList<Ingredient> list = new ArrayList<>();
        if (array == null) {
            return list;
        }
        for (int i = 0; i < array.length(); i++) {
            JSONObject ing = array.getJSONObject(i);
            list.add(new Ingredient(ing.optString("name", "")));
        }
        return list;
    }

    //Gets the instructions for the recipe
    private static ArrayList<String> parseInstructions(JSONObject recipeJSON) {
        ArrayList<String> steps = new ArrayList<>();

        JSONArray analyzed = recipeJSON.optJSONArray("analyzedInstructions");
        if (analyzed == null) {
            return steps;
        }

        for (int i = 0; i < analyzed.length(); i++) {
            JSONArray stepArray = analyzed.getJSONObject(i).optJSONArray("steps");
            if (stepArray == null) continue;

            for (int j = 0; j < stepArray.length(); j++) {
                String text = stepArray.getJSONObject(j).optString("step", "").trim();
                if (!text.isEmpty()) {
                    steps.add(text);
                }
            }
        }
        return steps;
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

}

