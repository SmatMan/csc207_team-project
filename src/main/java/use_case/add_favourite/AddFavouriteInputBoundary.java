package use_case.add_favourite;

/**
 * The input boundary for the Add Favourite Use Case.
 */
public interface AddFavouriteInputBoundary {

    /**
     * Executes the Add Favourite Use Case.
     * @param addFavouriteInputData the recipe to favourite
     */
    void execute(AddFavouriteInputData addFavouriteInputData);
}
