package use_case.prioritize_expiring;

import java.util.List;

/**
 * Gives a use case (e.g. a recipe search) the names of the ingredients the
 * user has marked as expiring soon, so it can build an
 * {@link ExpiringFirstOrdering}.
 */
public interface ExpiringIngredientsDataAccessInterface {

    /**
     * Returns the names of the pantry ingredients marked as expiring soon.
     * @return the expiring ingredient names (empty if none)
     */
    List<String> getExpiringIngredientNames();
}
