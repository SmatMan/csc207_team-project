package use_case.prioritize_expiring;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import entity.Ingredient;
import entity.Recipe;

/**
 * Orders recipes so that those using more of the user's expiring ingredients
 * come first.
 *
 * <p>This is the <b>Strategy</b> pattern: it is one interchangeable ordering
 * rule behind the standard {@link Comparator} interface. A recipe search can
 * sort with it, with another comparator, or with both chained (e.g.
 * {@code expiringFirst.thenComparing(byMissing)}) without changing its own
 * code, and this rule can be tested on its own.</p>
 *
 * <p>Two recipes using the same number of expiring ingredients compare as
 * equal (0), so a stable sort such as {@link java.util.List#sort} keeps their
 * existing order. Names are matched case-insensitively, and each expiring
 * ingredient counts once per recipe.</p>
 */
public final class ExpiringFirstOrdering implements Comparator<Recipe> {

    /** The expiring ingredient names, trimmed and lower-cased. */
    private final Set<String> expiringKeys = new HashSet<>();

    /**
     * Creates the ordering for the given expiring ingredients.
     * @param expiringIngredientNames names of the ingredients marked as
     *     expiring soon; null or blank names are ignored, and a null
     *     collection means none are expiring
     */
    public ExpiringFirstOrdering(
            final Collection<String> expiringIngredientNames) {
        if (expiringIngredientNames != null) {
            for (String name : expiringIngredientNames) {
                if (name != null && !name.isBlank()) {
                    expiringKeys.add(key(name));
                }
            }
        }
    }

    @Override
    public int compare(final Recipe first, final Recipe second) {
        // More expiring ingredients sorts earlier, so compare second to first.
        return Integer.compare(expiringCount(second), expiringCount(first));
    }

    /**
     * Counts how many different expiring ingredients a recipe uses.
     * @param recipe the recipe (null counts as none)
     * @return the number of distinct expiring ingredients among the recipe's
     *     used ingredients
     */
    public int expiringCount(final Recipe recipe) {
        if (recipe == null || expiringKeys.isEmpty()
                || recipe.getUsedIngredients() == null) {
            return 0;
        }
        final Set<String> matched = new HashSet<>();
        for (Ingredient ingredient : recipe.getUsedIngredients()) {
            if (ingredient != null
                    && expiringKeys.contains(key(ingredient.getName()))) {
                matched.add(key(ingredient.getName()));
            }
        }
        return matched.size();
    }

    private static String key(final String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
