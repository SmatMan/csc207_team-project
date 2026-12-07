package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * A list used to store recipes in a profile.
 */
public class RecipeList {
    private final String name;
    private final List<Integer> recipeIds = new ArrayList<>();

    public RecipeList(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("RecipeList name cannot be blank.");
        }
        this.name = name;
    }

    /**
     * Returns true if RecipeList is empty and false otherwise.
     * @return whether the list has no recipes
     */
    public boolean isEmpty() {
        return recipeIds.isEmpty();
    }

    /**
     * Returns the name of the RecipeList.
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns a copy of the recipeIds, in the order they were added.
     * @return the recipe ids
     */
    public List<Integer> getRecipeIds() {
        return new ArrayList<>(recipeIds);
    }

    /**
     * Returns true if the recipeId is in the RecipeList.
     * @param recipeId the recipe id to look for
     * @return whether the id is in the list
     */
    public boolean containsRecipeId(int recipeId) {
        return recipeIds.contains(recipeId);
    }

    /**
     * Adds a recipeId to RecipeList only if it is positive and isn't already in it.
     * @param recipeId the recipe id to add
     * @return true if it was added, false otherwise
     */
    public boolean addRecipeId(int recipeId) {
        if (recipeId <= 0 || recipeIds.contains(recipeId)) {
            return false;
        }
        recipeIds.add(recipeId);
        return true;
    }

    /**
     * Removes a recipeId from RecipeList.
     * @param recipeId the recipe id to remove
     * @return true if it was in the list, false otherwise
     */
    public boolean removeRecipeId(int recipeId) {
        // Integer.valueOf makes this remove the value, not the item at that index.
        return recipeIds.remove(Integer.valueOf(recipeId));
    }

    /**
     * Adds all recipes in recipeList into this RecipeList.
     * @param recipeList the list to copy recipes from
     */
    public void mergeRecipeList(RecipeList recipeList) {
        if (recipeList == null) {
            return;
        }
        for (int recipeId : recipeList.getRecipeIds()) {
            this.addRecipeId(recipeId);
        }
    }
}
