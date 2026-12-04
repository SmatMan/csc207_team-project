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
public class PantryOutputData {

    private final List<String> ingredientNames = new ArrayList<>();
    private final List<String> expiringIngredientNames = new ArrayList<>();

    /**
     * Takes a snapshot of the given pantry.
     * @param pantry the user's pantry
     */
    public PantryOutputData(Pantry pantry) {
        for (Ingredient ingredient : pantry.getIngredients()) {
            ingredientNames.add(ingredient.getName());
        }
        for (Ingredient ingredient : pantry.getExpiringIngredients()) {
            expiringIngredientNames.add(ingredient.getName());
        }
    }

    public List<String> getIngredientNames() {
        return Collections.unmodifiableList(ingredientNames);
    }

    public List<String> getExpiringIngredientNames() {
        return Collections.unmodifiableList(expiringIngredientNames);
    }
}
