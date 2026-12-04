package interface_adapter.pantry;

import java.util.ArrayList;
import java.util.List;

/**
 * The state for the Pantry View Model.
 */
public final class PantryState {

    /** The names of the ingredients in the pantry. */
    private List<String> ingredients = new ArrayList<>();
    /** The names of the ingredients marked as expiring soon. */
    private List<String> expiringIngredients = new ArrayList<>();
    /** The last error to show, or null if there is none. */
    private String error;

    /**
     * Returns the names of the ingredients in the pantry.
     * @return the ingredient names
     */
    public List<String> getIngredients() {
        return ingredients;
    }

    /**
     * Returns the names of the ingredients marked as expiring soon.
     * @return the expiring ingredient names
     */
    public List<String> getExpiringIngredients() {
        return expiringIngredients;
    }

    /**
     * Returns the error to show.
     * @return the error message, or null if there is none
     */
    public String getError() {
        return error;
    }

    /**
     * Sets the names of the ingredients in the pantry.
     * @param names the ingredient names
     */
    public void setIngredients(final List<String> names) {
        this.ingredients = names;
    }

    /**
     * Sets the names of the ingredients marked as expiring soon.
     * @param names the expiring ingredient names
     */
    public void setExpiringIngredients(final List<String> names) {
        this.expiringIngredients = names;
    }

    /**
     * Sets the error to show.
     * @param message the error message, or null to clear it
     */
    public void setError(final String message) {
        this.error = message;
    }

}
