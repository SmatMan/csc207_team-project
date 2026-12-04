package entity;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PantryTest {

    private final Ingredient eggs = new Ingredient("Eggs");
    private final Ingredient rice = new Ingredient("Rice");

    private Pantry pantry;

    @BeforeEach
    void setUp() {
        pantry = new Pantry();
    }

    @Test
    void newPantryIsEmpty() {
        assertTrue(pantry.getIngredients().isEmpty());
    }

    @Test
    void addKeepsInsertionOrder() {
        assertTrue(pantry.add(rice));
        assertTrue(pantry.add(eggs));
        assertEquals(List.of(rice, eggs), pantry.getIngredients());
    }

    @Test
    void addIgnoresCaseInsensitiveDuplicate() {
        pantry.add(eggs);
        assertFalse(pantry.add(new Ingredient("EGGS")));
        assertEquals(1, pantry.getIngredients().size());
        assertEquals("Eggs", pantry.getIngredients().get(0).getName());
    }

    @Test
    void removeIsCaseInsensitive() {
        pantry.add(eggs);
        assertTrue(pantry.remove(new Ingredient("eggs")));
        assertFalse(pantry.contains(eggs));
    }

    @Test
    void removeMissingReturnsFalse() {
        assertFalse(pantry.remove(eggs));
    }

    @Test
    void savedPantryDropsDuplicates() {
        final Pantry saved = new Pantry(List.of(eggs, rice, new Ingredient("rice")));
        assertEquals(List.of(eggs, rice), saved.getIngredients());
    }

    @Test
    void ingredientsCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> pantry.getIngredients().add(eggs));
    }

    @Test
    void markAndUnmarkExpiring() {
        pantry.add(eggs);
        assertTrue(pantry.setExpiring(eggs, true));
        assertTrue(pantry.isExpiring(new Ingredient("EGGS")));
        assertEquals(List.of(eggs), pantry.getExpiringIngredients());

        assertTrue(pantry.setExpiring(eggs, false));
        assertFalse(pantry.isExpiring(eggs));
        assertTrue(pantry.getExpiringIngredients().isEmpty());
    }

    @Test
    void markingMissingIngredientReturnsFalse() {
        assertFalse(pantry.setExpiring(eggs, true));
        assertFalse(pantry.isExpiring(eggs));
        assertTrue(pantry.getExpiringIngredients().isEmpty());
    }

    @Test
    void removeClearsExpiringMark() {
        pantry.add(eggs);
        pantry.setExpiring(eggs, true);
        pantry.remove(eggs);
        assertFalse(pantry.isExpiring(eggs));

        // Adding it back starts unmarked: the old mark is gone, not hidden.
        pantry.add(eggs);
        assertFalse(pantry.isExpiring(eggs));
    }

    @Test
    void expiringIsAlwaysSubsetOfPantry() {
        final Ingredient milk = new Ingredient("Milk");
        final Pantry saved = new Pantry(List.of(eggs, rice), List.of(rice, milk));
        assertEquals(List.of(rice), saved.getExpiringIngredients());
        assertFalse(saved.isExpiring(milk));
        assertTrue(saved.getIngredients().containsAll(saved.getExpiringIngredients()));
    }

    @Test
    void expiringIngredientsFollowPantryOrder() {
        pantry.add(rice);
        pantry.add(eggs);
        pantry.setExpiring(eggs, true);
        pantry.setExpiring(rice, true);
        assertEquals(List.of(rice, eggs), pantry.getExpiringIngredients());
    }

    @Test
    void expiringIngredientsCannotBeChangedFromOutside() {
        pantry.add(eggs);
        assertThrows(UnsupportedOperationException.class, () -> pantry.getExpiringIngredients().add(eggs));
    }
}
