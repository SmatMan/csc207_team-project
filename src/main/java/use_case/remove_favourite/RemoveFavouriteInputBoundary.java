package use_case.remove_favourite;

/**
 * The input boundary for the Remove Favourite Use Case.
 */
public interface RemoveFavouriteInputBoundary {

    /**
     * Executes the Remove Favourite Use Case.
     * @param removeFavouriteInputData the recipe to remove
     */
    void execute(RemoveFavouriteInputData removeFavouriteInputData);
}
