package data_access;

import java.util.List;

import entity.Recipe;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}