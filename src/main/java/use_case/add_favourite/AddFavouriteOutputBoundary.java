package use_case.add_favourite;

import use_case.favourites.FavouritesOutputData;

/**
 * The output boundary for the Add Favourite Use Case.
 */
public interface AddFavouriteOutputBoundary {

    /**
     * Prepares the success view for the Add Favourite Use Case.
     * @param outputData the updated favourites
     */
    void prepareSuccessView(FavouritesOutputData outputData);

    /**
     * Prepares the failure view for the Add Favourite Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
