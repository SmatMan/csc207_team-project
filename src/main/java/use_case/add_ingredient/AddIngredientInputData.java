package use_case.add_ingredient;

/**
 * The Input Data for the Add Ingredient Use Case.
 */
public final class AddIngredientInputData {

    /** The name the user typed. */
    private final String ingredientName;

    /**
     * Creates the input data.
     * @param name the ingredient to add
     */
    public AddIngredientInputData(final String name) {
        this.ingredientName = name;
    }

    String getIngredientName() {
        return ingredientName;
    }

}
