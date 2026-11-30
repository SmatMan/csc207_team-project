package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class UserProfileTest {

    // Reuse the same Dairy category across the tests.
    private final Intolerance dairy = new Intolerance("Dairy", List.of(new Ingredient("Milk"), new Ingredient("Butter")));

    // Trim "  Home  " to "Home".
    @Test
    void storesTrimmedNameAndIntolerances() {
        final UserProfile profile = new UserProfile("  Home  ", List.of(dairy));

        assertEquals("Home", profile.getName());
        assertEquals(List.of(dairy), profile.getIntolerances());
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new UserProfile(" ", List.of(dairy)));
    }

    // Accept a profile with an empty category list.
    @Test
    void allowsNoIntolerances() {
        final UserProfile profile = new UserProfile("Home", List.of());

        assertEquals(List.of(), profile.getIntolerances());
    }

    // Mark the ingredient with exclude(), then check it with a different capitalization.
    @Test
    void excludeMarksIngredientExcluded() {
        final UserProfile profile = new UserProfile("Home", List.of(dairy));

        profile.exclude(new Ingredient("Milk"));

        assertTrue(profile.isExcluded(new Ingredient("milk")));
    }

    // Milk belongs to the category but starts out available until exclude() is called.
    @Test
    void buildingIntoleranceDoesNotAutoExclude() {
        final UserProfile profile = new UserProfile("Home", List.of(dairy));

        assertEquals(false, profile.isExcluded(new Ingredient("Milk")));
    }

    // Reject Beef because it is absent from Dairy.
    @Test
    void excludeRejectsIngredientNotInAnyIntolerance() {
        final UserProfile profile = new UserProfile("Home", List.of(dairy));

        assertThrows(IllegalArgumentException.class, () -> profile.exclude(new Ingredient("Beef")));
    }
}
