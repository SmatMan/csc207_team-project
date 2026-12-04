package use_case.set_expiring;

/**
 * The Input Data for the Set Expiring Use Case: which ingredient, and the mark it
 * should end up with. It is an explicit target state rather than a toggle, so
 * repeating the same request (e.g. a double click) gives the same result.
 */
public class SetExpiringInputData {

    private final String ingredientName;
    private final boolean expiring;

    /**
     * Creates the input data.
     * @param ingredientName the ingredient to mark or unmark
     * @param expiring true to mark it as expiring soon, false to clear the mark
     */
    public SetExpiringInputData(String ingredientName, boolean expiring) {
        this.ingredientName = ingredientName;
        this.expiring = expiring;
    }

    String getIngredientName() {
        return ingredientName;
    }

    boolean isExpiring() {
        return expiring;
    }
}
