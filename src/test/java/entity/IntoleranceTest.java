package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class IntoleranceTest {

    // Check that the getters preserve the supplied values and their order.
    @Test
    void storesNameAndIngredients() {
        final Intolerance dairy = new Intolerance("Dairy", List.of(new Ingredient("Milk"), new Ingredient("Butter")));

        assertEquals("Dairy", dairy.getName());
        assertEquals(List.of(new Ingredient("Milk"), new Ingredient("Butter")), dairy.getIngredients());
    }

    // Reject a name made up of spaces.
    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Intolerance("  ", List.of(new Ingredient("Milk"))));
    }

    // Reject a category with an empty ingredient list.
    @Test
    void rejectsEmptyIngredientList() {
        assertThrows(IllegalArgumentException.class, () -> new Intolerance("Dairy", List.of()));
    }

    // Treat "Milk" and "milk" as duplicate ingredients.
    @Test
    void rejectsDuplicateIngredientsCaseInsensitively() {
        assertThrows(IllegalArgumentException.class,
                () -> new Intolerance("Dairy", List.of(new Ingredient("Milk"), new Ingredient("milk"))));
    }

    // Look up "Milk" with a lowercase query.
    @Test
    void containsIsCaseInsensitive() {
        final Intolerance dairy = new Intolerance("Dairy", List.of(new Ingredient("Milk")));

        assertEquals(true, dairy.contains(new Ingredient("milk")));
    }
}
