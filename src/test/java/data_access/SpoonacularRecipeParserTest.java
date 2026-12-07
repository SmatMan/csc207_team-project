package data_access;

import java.util.List;

import entity.Recipe;
import use_case.find_recipes.IngredientLine;
import use_case.find_recipes.RecipeDetails;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpoonacularRecipeParserTest {

    private static final String SAMPLE =
            "{ \"results\": [ { "
                    + "\"id\": 123, "
                    + "\"title\": \"Tomato Pasta\", "
                    + "\"image\": \"https://example.com/pasta.jpg\", "
                    + "\"readyInMinutes\": 25, "
                    + "\"diets\": [\"vegan\", \"gluten free\"], "
                    + "\"extendedIngredients\": [{\"name\": \"tomato\"}, {\"name\": \"pasta\"}], "
                    + "\"missedIngredients\": [{\"name\": \"pasta\"}], "
                    + "\"usedIngredients\": [{\"name\": \"tomato\"}], "
                    + "\"analyzedInstructions\": [ {\"steps\": [ "
                    + "{\"step\": \"Boil pasta.\"}, {\"step\": \"Add sauce.\"} ]} ] "
                    + "} ] }";

    private final SpoonacularRecipeParser parser = new SpoonacularRecipeParser();

    @Test
    void parsesAllFields() {
        final List<Recipe> recipes = parser.parse(SAMPLE);

        assertEquals(1, recipes.size());
        final Recipe recipe = recipes.get(0);
        assertEquals(123, recipe.getId());
        assertEquals("Tomato Pasta", recipe.getName());
        assertEquals(25, recipe.getReadyInMinutes());
        assertEquals(2, recipe.getDiets().size());
        assertEquals(2, recipe.getIngredients().size());
        assertEquals(1, recipe.getMissingIngredients().size());
        assertEquals(1, recipe.getUsedIngredients().size());
        assertEquals(2, recipe.getInstructions().size());
        assertEquals("Boil pasta.", recipe.getInstructions().get(0));
    }

    @Test
    void noResultsKeyReturnsEmptyList() {
        assertTrue(parser.parse("{\"message\": \"error\"}").isEmpty());
    }

    @Test
    void missingOptionalFieldsGiveEmptyLists() {
        final String json = "{\"results\": [{\"id\": 1, \"title\": \"Plain\"}]}";
        final Recipe recipe = parser.parse(json).get(0);

        assertTrue(recipe.getInstructions().isEmpty());
        assertTrue(recipe.getDiets().isEmpty());
        assertTrue(recipe.getMissingIngredients().isEmpty());
    }

    @Test
    void detailsKeepIngredientAmountsAndRecipeInformation() {
        final String json = "{\"results\": [{\"id\": 7, \"title\": \"Pancakes\", "
                + "\"spoonacularScore\": 81.5, \"healthScore\": 12, \"servings\": 4, "
                + "\"readyInMinutes\": 20, \"preparationMinutes\": -1, "
                + "\"summary\": \"Fluffy <b>pancakes</b>.\", "
                + "\"sourceName\": \"Example\", \"sourceUrl\": \"https://example.com/p\", "
                + "\"usedIngredients\": [{\"name\": \"flour\", \"amount\": 1.5, \"unit\": \"cups\", "
                + "\"original\": \"1 1/2 cups flour\"}], "
                + "\"missedIngredients\": [{\"name\": \"maple syrup\", \"amount\": 2, \"unit\": \"tbsp\"}]}]}";

        final SpoonacularRecipeParser.Batch batch = parser.parseBatch(json);
        final RecipeDetails details = batch.getDetailsById().get(7);

        final IngredientLine flour = details.getUsedLines().get(0);
        assertEquals("flour", flour.getName());
        assertEquals(1.5, flour.getAmount());
        assertEquals("cups", flour.getUnit());
        assertEquals("1 1/2 cups flour", flour.getOriginal());
        assertEquals(2.0, details.getMissedLines().get(0).getAmount());
        assertEquals("tbsp", details.getMissedLines().get(0).getUnit());

        assertEquals(81.5, details.getScore());
        assertEquals(12.0, details.getHealthScore());
        assertEquals(4, details.getServings());
        assertEquals(20, details.getReadyInMinutes());
        // Spoonacular sends -1 when the prep time is unknown.
        assertNull(details.getPreparationMinutes());
        assertEquals("Fluffy <b>pancakes</b>.", details.getSummaryHtml());
        assertEquals("https://example.com/p", details.getSourceUrl());
    }
}