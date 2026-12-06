package use_case.pantry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import entity.Ingredient;
import entity.Pantry;

/**
 * Output Data shared by the pantry use cases: a snapshot of the pantry (its
 * ingredients, and which of them are expiring soon) as plain strings, so the
 * presenter never touches entities.
 */
public final class PantryOutputData {

    /** The names of every ingredient, in pantry order. */
    private final List<String> ingredientNames = new ArrayList<>();
    /** The names of the ingredients marked as expiring soon. */
    private final List<String> expiringIngredientNames = new ArrayList<>();

    /**
     * Takes a snapshot of the given pantry.
     * @param pantry the user's pantry
     */
    public PantryOutputData(final Pantry pantry) {
        for (Ingredient ingredient : pantry.getIngredients()) {
            ingredientNames.add(ingredient.getName());
        }
        for (Ingredient ingredient : pantry.getExpiringIngredients()) {
            expiringIngredientNames.add(ingredient.getName());
        }
    }

    /**
     * Returns the names of every ingredient in the pantry.
     * @return the ingredient names, in pantry order
     */
    public List<String> getIngredientNames() {
        return Collections.unmodifiableList(ingredientNames);
    }

    /**
     * Returns the names of the ingredients marked as expiring soon.
     * @return the expiring ingredient names, in pantry order
     */
    public List<String> getExpiringIngredientNames() {
        return Collections.unmodifiableList(expiringIngredientNames);
    }
}
