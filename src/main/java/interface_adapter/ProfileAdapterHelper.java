package interface_adapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entity.Intolerance;
import use_case.profile_shared.IntoleranceCatalogue;
import use_case.profile_shared.IntoleranceInputData;

/**
 * Converts catalogue entries to checklist options and checklist selections to use-case input
 * for both profile controllers.
 */
public final class ProfileAdapterHelper {

    private ProfileAdapterHelper() {
    }

    /**
     * Converts the catalogue's categories and ingredients into view-friendly options.
     * @param catalogue the intolerance catalogue
     * @return the available intolerance options
     */
    public static List<IntoleranceOption> toOptions(IntoleranceCatalogue catalogue) {
        final List<IntoleranceOption> options = new ArrayList<>();
        for (Intolerance intolerance : catalogue.getAvailableIntolerances()) {
            final List<String> ingredientNames = new ArrayList<>();
            intolerance.getIngredients().forEach(ingredient -> ingredientNames.add(ingredient.getName()));
            options.add(new IntoleranceOption(intolerance.getName(), ingredientNames));
        }
        return options;
    }

    /**
     * Converts checked ingredient names grouped by category into {@link IntoleranceInputData}.
     * @param selectionsByCategory each ticked category's name, mapped to its ticked ingredient names
     * @return the list of category selections for the use case
     */
    public static List<IntoleranceInputData> toInputData(Map<String, List<String>> selectionsByCategory) {
        final List<IntoleranceInputData> intolerances = new ArrayList<>();
        selectionsByCategory.forEach((category, ingredientNames) ->
                intolerances.add(new IntoleranceInputData(category, ingredientNames)));
        return intolerances;
    }
}
