package entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The ingredients the user has at home. Each ingredient appears at most once
 * (compared case-insensitively, as {@link Ingredient} does), in the order it was added.
 *
 * <p>Some ingredients can be marked as expiring soon. The pantry keeps the marked
 * ingredients itself and guarantees they are always a subset of its ingredients:
 * only an ingredient in the pantry can be marked, and removing one clears its mark.</p>
 */
public class Pantry {

    private final Set<Ingredient> ingredients = new LinkedHashSet<>();
    private final Set<Ingredient> expiring = new LinkedHashSet<>();

    /**
     * Creates an empty pantry.
     */
    public Pantry() {
    }

    /**
     * Recreates a saved pantry. Duplicates are kept only once.
     * @param ingredients the ingredients in the pantry
     */
    public Pantry(Collection<Ingredient> ingredients) {
        this.ingredients.addAll(ingredients);
    }

    /**
     * Recreates a saved pantry along with its expiring marks. Duplicates are kept only once,
     * and marks on ingredients that aren't in the pantry are dropped.
     * @param ingredients the ingredients in the pantry
     * @param expiringIngredients the ingredients marked as expiring soon
     */
    public Pantry(Collection<Ingredient> ingredients, Collection<Ingredient> expiringIngredients) {
        this(ingredients);
        for (Ingredient ingredient : expiringIngredients) {
            setExpiring(ingredient, true);
        }
    }

    /**
     * Returns every ingredient in the pantry, in the order they were added.
     * @return the ingredients
     */
    public List<Ingredient> getIngredients() {
        return Collections.unmodifiableList(new ArrayList<>(ingredients));
    }

    /**
     * Returns whether the pantry holds the given ingredient.
     * @param ingredient the ingredient to look for
     * @return true if it is in the pantry
     */
    public boolean contains(Ingredient ingredient) {
        return ingredients.contains(ingredient);
    }

    /**
     * Adds an ingredient, unless the pantry already holds it.
     * @param ingredient the ingredient to add
     * @return true if it was added, false if it was already there
     */
    public boolean add(Ingredient ingredient) {
        return ingredients.add(ingredient);
    }

    /**
     * Removes an ingredient.
     * @param ingredient the ingredient to remove
     * @return true if it was removed, false if it wasn't in the pantry
     */
    public boolean remove(Ingredient ingredient) {
        expiring.remove(ingredient);
        return ingredients.remove(ingredient);
    }

    /**
     * Marks or unmarks an ingredient in the pantry as expiring soon.
     * @param ingredient the ingredient to mark or unmark
     * @param isExpiring true to mark it as expiring soon, false to clear the mark
     * @return true if the ingredient is in the pantry (so its mark now matches isExpiring),
     *     false if it isn't in the pantry and nothing changed
     */
    public boolean setExpiring(Ingredient ingredient, boolean isExpiring) {
        if (!ingredients.contains(ingredient)) {
            return false;
        }
        if (isExpiring) {
            expiring.add(ingredient);
        }
        else {
            expiring.remove(ingredient);
        }
        return true;
    }

    /**
     * Returns whether an ingredient is marked as expiring soon.
     * @param ingredient the ingredient to check
     * @return true if it is in the pantry and marked as expiring soon
     */
    public boolean isExpiring(Ingredient ingredient) {
        return expiring.contains(ingredient);
    }

    /**
     * Returns the ingredients marked as expiring soon, in pantry order.
     * @return the expiring ingredients
     */
    public List<Ingredient> getExpiringIngredients() {
        final List<Ingredient> result = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            if (expiring.contains(ingredient)) {
                result.add(ingredient);
            }
        }
        return Collections.unmodifiableList(result);
    }
}
