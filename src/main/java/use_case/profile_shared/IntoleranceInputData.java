package use_case.profile_shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds one submitted category and the ingredient names checked under it.
 * The validator matches those strings against the catalogue.
 */
public class IntoleranceInputData {

    private final String categoryName;
    private final List<String> ingredientNames;

    /**
     * Captures the checked ingredient names for one category.
     * @param categoryName the category name, e.g. "Dairy"
     * @param ingredientNames the ingredient names ticked under it
     */
    public IntoleranceInputData(String categoryName, List<String> ingredientNames) {
        this.categoryName = categoryName;
        // Keep an immutable copy of the submitted ingredient names.
        this.ingredientNames = Collections.unmodifiableList(new ArrayList<>(ingredientNames));
    }

    public String getCategoryName() {
        return categoryName;
    }

    public List<String> getIngredientNames() {
        return ingredientNames;
    }
}
