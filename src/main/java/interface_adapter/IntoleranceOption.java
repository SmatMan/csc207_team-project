package interface_adapter;

import java.util.List;

/**
 * Holds one category and its ingredient names for the checkbox list. The controllers
 * use it for catalogue entries, and the edit presenter uses it for saved selections.
 * The view can build the checklist without importing {@link entity.Intolerance}.
 */
public class IntoleranceOption {

    private final String categoryName;
    private final List<String> ingredientNames;

    public IntoleranceOption(String categoryName, List<String> ingredientNames) {
        this.categoryName = categoryName;
        this.ingredientNames = ingredientNames;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public List<String> getIngredientNames() {
        return ingredientNames;
    }
}
