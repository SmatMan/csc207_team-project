package use_case.prioritize_expiring;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import entity.Ingredient;
import entity.Recipe;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExpiringFirstOrderingTest {

    private static int nextId = 1;

    /** A recipe that uses the given pantry ingredients. */
    private static Recipe recipe(String name, String... used) {
        final List<Ingredient> usedIngredients = new ArrayList<>();
        for (String ingredient : used) {
            usedIngredients.add(new Ingredient(ingredient));
        }
        return new Recipe(nextId++, name, null, 10, null, usedIngredients, null, usedIngredients, null);
    }

    private static List<String> names(List<Recipe> recipes) {
        final List<String> names = new ArrayList<>();
        for (Recipe recipe : recipes) {
            names.add(recipe.getName());
        }
        return names;
    }

    @Test
    void moreExpiringIngredientsComeFirst() {
        final List<Recipe> recipes = new ArrayList<>(List.of(
                recipe("Plain rice", "Rice"),
                recipe("Milk only", "Milk", "Rice"),
                recipe("Milk and spinach", "Milk", "Spinach")));

        recipes.sort(new ExpiringFirstOrdering(List.of("Milk", "Spinach")));

        assertEquals(List.of("Milk and spinach", "Milk only", "Plain rice"), names(recipes));
    }

    @Test
    void tiesKeepTheExistingOrder() {
        final List<Recipe> recipes = new ArrayList<>(List.of(
                recipe("A", "Rice"),
                recipe("B", "Milk"),
                recipe("C", "Eggs"),
                recipe("D", "Milk", "Rice"),
                recipe("E", "Bread")));

        recipes.sort(new ExpiringFirstOrdering(List.of("Milk")));

        // B and D tie (one expiring each) and keep B-before-D; A, C, E keep their order too.
        assertEquals(List.of("B", "D", "A", "C", "E"), names(recipes));
    }

    @Test
    void tieComparesAsZero() {
        final ExpiringFirstOrdering ordering = new ExpiringFirstOrdering(List.of("Milk"));
        assertEquals(0, ordering.compare(recipe("A", "Milk"), recipe("B", "Milk", "Rice")));
    }

    @Test
    void noExpiringIngredientsLeavesOrderUnchanged() {
        final List<Recipe> recipes = new ArrayList<>(List.of(
                recipe("C", "Milk"), recipe("A", "Rice"), recipe("B", "Eggs")));

        recipes.sort(new ExpiringFirstOrdering(Collections.emptyList()));

        assertEquals(List.of("C", "A", "B"), names(recipes));
    }

    @Test
    void matchingIsCaseInsensitive() {
        final ExpiringFirstOrdering ordering = new ExpiringFirstOrdering(List.of("  MILK "));
        assertEquals(1, ordering.expiringCount(recipe("Pancakes", "milk")));
        assertTrue(ordering.compare(recipe("Pancakes", "Milk"), recipe("Toast", "Bread")) < 0);
    }

    @Test
    void eachExpiringIngredientCountsOnce() {
        final ExpiringFirstOrdering ordering = new ExpiringFirstOrdering(List.of("Milk", "milk"));
        assertEquals(1, ordering.expiringCount(recipe("Custard", "Milk", "MILK")));
    }

    @Test
    void nullAndEmptyInputsAreSafe() {
        final ExpiringFirstOrdering noNames = new ExpiringFirstOrdering(null);
        assertEquals(0, noNames.expiringCount(recipe("A", "Milk")));

        final ExpiringFirstOrdering ordering = new ExpiringFirstOrdering(Arrays.asList("Milk", null, "  "));
        assertEquals(0, ordering.expiringCount(null));
        assertEquals(0, ordering.expiringCount(recipe("Nothing used")));
        // Recipe turns a null used-ingredients list into an empty one.
        final Recipe nullUsed = new Recipe(nextId++, "Null used", null, 5, null, new ArrayList<>(), null, null, null);
        assertEquals(0, ordering.expiringCount(nullUsed));

        final List<Ingredient> withNull = new ArrayList<>();
        withNull.add(null);
        withNull.add(new Ingredient("Milk"));
        final Recipe nullEntry = new Recipe(nextId++, "Null entry", null, 5, null, withNull, null, withNull, null);
        assertEquals(1, ordering.expiringCount(nullEntry));

        final List<Recipe> empty = new ArrayList<>();
        empty.sort(ordering);
        assertTrue(empty.isEmpty());
    }
}
