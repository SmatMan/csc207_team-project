package entity;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipeListTest {

    @Test
    void blankNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new RecipeList("  "));
        assertThrows(IllegalArgumentException.class, () -> new RecipeList(null));
    }

    @Test
    void favouriteListIsAlwaysCalledFavourites() {
        assertEquals("Favourites", new FavouriteList().getName());
    }

    @Test
    void addKeepsOrderAndIgnoresDuplicates() {
        final RecipeList list = new RecipeList("Dinners");
        assertTrue(list.addRecipeId(30));
        assertTrue(list.addRecipeId(10));
        assertFalse(list.addRecipeId(30));
        assertEquals(List.of(30, 10), list.getRecipeIds());
    }

    @Test
    void nonPositiveIdsAreNotAdded() {
        final RecipeList list = new RecipeList("Dinners");
        assertFalse(list.addRecipeId(0));
        assertFalse(list.addRecipeId(-4));
        assertTrue(list.isEmpty());
    }

    @Test
    void removeRemovesTheValueNotTheIndex() {
        final RecipeList list = new RecipeList("Dinners");
        list.addRecipeId(1);
        list.addRecipeId(2);
        list.addRecipeId(1000);
        // 1000 is not a valid index; a remove-by-index bug would throw here.
        assertTrue(list.removeRecipeId(1000));
        assertTrue(list.removeRecipeId(1));
        assertEquals(List.of(2), list.getRecipeIds());
        assertFalse(list.removeRecipeId(1));
    }

    @Test
    void containsFindsOnlyAddedIds() {
        final RecipeList list = new RecipeList("Dinners");
        list.addRecipeId(5);
        assertTrue(list.containsRecipeId(5));
        assertFalse(list.containsRecipeId(6));
    }

    @Test
    void getRecipeIdsReturnsACopy() {
        final RecipeList list = new RecipeList("Dinners");
        list.addRecipeId(5);
        list.getRecipeIds().clear();
        assertEquals(List.of(5), list.getRecipeIds());
    }

    @Test
    void mergeAddsOnlyNewIds() {
        final RecipeList first = new RecipeList("A");
        first.addRecipeId(1);
        first.addRecipeId(2);
        final RecipeList second = new RecipeList("B");
        second.addRecipeId(2);
        second.addRecipeId(3);
        first.mergeRecipeList(second);
        first.mergeRecipeList(null);
        assertEquals(List.of(1, 2, 3), first.getRecipeIds());
    }
}
