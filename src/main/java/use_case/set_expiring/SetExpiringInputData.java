package use_case.set_expiring;

/**
 * The Input Data for the Set Expiring Use Case: which ingredient, and the
 * mark it should end up with. It is an explicit target state rather than a
 * toggle, so repeating the same request (e.g. a double click) gives the same
 * result.
 */
public final class SetExpiringInputData {

    /** The ingredient to mark or unmark. */
    private final String ingredientName;
    /** True to mark it as expiring soon, false to clear the mark. */
    private final boolean expiring;

    /**
     * Creates the input data.
     * @param name the ingredient to mark or unmark
     * @param isExpiring true to mark it as expiring soon, false to clear
     *     the mark
     */
    public SetExpiringInputData(final String name, final boolean isExpiring) {
        this.ingredientName = name;
        this.expiring = isExpiring;
    }

    String getIngredientName() {
        return ingredientName;
    }

    boolean isExpiring() {
        return expiring;
    }
}
