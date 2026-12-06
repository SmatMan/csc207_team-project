package use_case.remove_ingredient;

/**
 * The Input Data for the Remove Ingredient Use Case.
 */
public final class RemoveIngredientInputData {

    /** The name of the ingredient to remove. */
    private final String ingredientName;

    /**
     * Creates the input data.
     * @param name the ingredient to remove
     */
    public RemoveIngredientInputData(final String name) {
        this.ingredientName = name;
    }

    String getIngredientName() {
        return ingredientName;
    }

}
