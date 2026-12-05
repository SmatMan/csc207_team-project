package use_case.profile_shared;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import entity.Ingredient;
import entity.Intolerance;

/**
 * Checks the submitted selections against the catalogue and builds {@link Intolerance}
 * objects from them. Create and edit use the same rules.
 */
public final class IntoleranceSelectionValidator {

    private IntoleranceSelectionValidator() {
    }

    /**
     * Builds one intolerance per submitted category, stopping at the first invalid selection.
     * @param catalogue the available categories to validate against
     * @param submissions the submitted category selections
     * @return the built Intolerance list, one per submission
     * @throws IllegalArgumentException on the first invalid submission
     */
    public static List<Intolerance> buildIntolerances(IntoleranceCatalogue catalogue,
                                                        List<IntoleranceInputData> submissions) {
        final List<Intolerance> available = catalogue.getAvailableIntolerances();
        final Set<String> seenCategories = new LinkedHashSet<>();
        final List<Intolerance> built = new ArrayList<>();

        for (IntoleranceInputData submission : submissions) {
            // Look up the submitted category without regard to case.
            final Intolerance category = findCategory(available, submission.getCategoryName());
            if (category == null) {
                throw new IllegalArgumentException("Unknown category: " + submission.getCategoryName());
            }
            // A false result from add() means the category is already in the set.
            // Reject the second submission of that category.
            if (!seenCategories.add(category.getName().toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Category submitted more than once: " + category.getName());
            }
            if (submission.getIngredientNames().isEmpty()) {
                throw new IllegalArgumentException(
                        "Category \"" + category.getName() + "\" needs at least one ingredient");
            }

            final List<Ingredient> selected = new ArrayList<>();
            for (String ingredientName : submission.getIngredientNames()) {
                final Ingredient ingredient = new Ingredient(ingredientName);
                // Check that the ingredient belongs to the category. "Beef" under "Dairy" fails here.
                if (!category.contains(ingredient)) {
                    throw new IllegalArgumentException(
                            ingredient + " is not in category \"" + category.getName() + "\"");
                }
                // Reject duplicates within a category, even if the capitalization differs.
                if (selected.contains(ingredient)) {
                    throw new IllegalArgumentException("Duplicate ingredient: " + ingredient);
                }
                selected.add(ingredient);
            }

            // Save the category name as spelled in the catalogue.
            // An ingredient may appear under more than one catalogue category.
            // Allow that overlap in the submitted selections.
            built.add(new Intolerance(category.getName(), selected));
        }
        return built;
    }

    // Find the category by name, ignoring case. Return null when it is missing.
    private static Intolerance findCategory(List<Intolerance> available, String name) {
        for (Intolerance intolerance : available) {
            if (intolerance.getName().equalsIgnoreCase(name)) {
                return intolerance;
            }
        }
        return null;
    }
}
