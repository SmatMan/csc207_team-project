package use_case.remove_favourite;

import use_case.favourites.FavouritesOutputData;

/**
 * The output boundary for the Remove Favourite Use Case.
 */
public interface RemoveFavouriteOutputBoundary {

    /**
     * Prepares the success view for the Remove Favourite Use Case.
     * @param outputData the updated favourites
     */
    void prepareSuccessView(FavouritesOutputData outputData);

    /**
     * Prepares the failure view for the Remove Favourite Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
