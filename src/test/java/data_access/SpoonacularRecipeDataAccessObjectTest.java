package data_access;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entity.Ingredient;
import entity.Recipe;
import org.junit.jupiter.api.Test;
import use_case.find_recipes.IngredientLine;
import use_case.find_recipes.RecipeDetails;
import use_case.find_recipes.RecipeFilter;
import use_case.find_recipes.RecipeSearchException;
import use_case.find_recipes.RecipeSearchResult;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks that one API call's batch is served as pages (issue #33), with a fake in place of
 * the API so no quota is used.
 */
class SpoonacularRecipeDataAccessObjectTest {

    private final List<String> calls = new ArrayList<>();
    private boolean failing;

    private final SpoonacularRecipeDataAccessObject dao = new SpoonacularRecipeDataAccessObject(
            (ingredients, filter) -> {
                calls.add(filter.getCuisine());
                if (failing) {
                    throw new IllegalStateException("402 daily limit");
                }
                final List<Recipe> batch = new ArrayList<>();
                for (int id = 1; id <= 25; id++) {
                    batch.add(new Recipe(id, "Recipe " + id, null, 0, null,
                            List.of(), List.of(), List.of(), null));
                }
                // Recipe 1 comes with its ingredient amounts.
                final RecipeDetails details = RecipeDetails.builder()
                        .usedLines(List.of(new IngredientLine("eggs", 2.0, "", "2 eggs")))
                        .build();
                return new SpoonacularRecipeParser.Batch(batch, Map.of(1, details));
            });

    private static List<Ingredient> pantry(String... names) {
        final List<Ingredient> ingredients = new ArrayList<>();
        for (String name : names) {
            ingredients.add(new Ingredient(name));
        }
        return ingredients;
    }

    private static List<Integer> ids(RecipeSearchResult result) {
        final List<Integer> ids = new ArrayList<>();
        for (Recipe recipe : result.getRecipes()) {
            ids.add(recipe.getId());
        }
        return ids;
    }

    @Test
    void openingARecipeGivesTheDetailsFromTheSearch() throws RecipeSearchException {
        final RecipeSearchResult page = dao.findRecipes(pantry("eggs"), RecipeFilter.NONE, 0, 10);

        assertEquals(2.0, page.getDetails(1).getUsedLines().get(0).getAmount());
        assertEquals(2.0, dao.getDetails(1).getUsedLines().get(0).getAmount());
        assertNull(dao.getDetails(2));
    }

    @Test
    void pagesAreSlicesOfOneCall() throws RecipeSearchException {
        final RecipeSearchResult first = dao.findRecipes(pantry("eggs", "rice"), RecipeFilter.NONE, 0, 10);
        final RecipeSearchResult second = dao.findRecipes(pantry("eggs", "rice"), RecipeFilter.NONE, 10, 10);
        final RecipeSearchResult last = dao.findRecipes(pantry("eggs", "rice"), RecipeFilter.NONE, 20, 10);

        assertEquals(1, calls.size());
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), ids(first));
        assertEquals(11, ids(second).get(0));
        assertEquals(List.of(21, 22, 23, 24, 25), ids(last));
        assertEquals(25, last.getTotalResults());
        assertTrue(dao.findRecipes(pantry("eggs", "rice"), RecipeFilter.NONE, 30, 10).getRecipes().isEmpty());
        assertNotNull(dao.getRecipe(25));
    }

    @Test
    void sameSearchAgainReusesTheBatch() throws RecipeSearchException {
        dao.findRecipes(pantry("eggs", "rice"), RecipeFilter.NONE, 0, 10);
        // Same pantry in another order and case.
        dao.findRecipes(pantry("Rice", "EGGS"), RecipeFilter.NONE, 0, 10);
        assertEquals(1, calls.size());
    }

    @Test
    void newIngredientsOrFilterCallAgain() throws RecipeSearchException {
        dao.findRecipes(pantry("eggs"), RecipeFilter.NONE, 0, 10);
        dao.findRecipes(pantry("eggs", "rice"), RecipeFilter.NONE, 0, 10);
        dao.findRecipes(pantry("eggs", "rice"), new RecipeFilter(null, "Italian"), 0, 10);
        dao.findRecipes(pantry("eggs", "rice"), new RecipeFilter("main course", "Italian"), 0, 10);
        assertEquals(java.util.Arrays.asList(null, null, "Italian", "Italian"), calls);
    }

    @Test
    void failedCallIsReportedAndTriedAgainNextTime() {
        failing = true;
        assertThrows(RecipeSearchException.class,
                () -> dao.findRecipes(pantry("eggs"), RecipeFilter.NONE, 0, 10));
        failing = false;
        assertDoesNotThrow(() -> dao.findRecipes(pantry("eggs"), RecipeFilter.NONE, 0, 10));
        assertEquals(2, calls.size());
    }
}
