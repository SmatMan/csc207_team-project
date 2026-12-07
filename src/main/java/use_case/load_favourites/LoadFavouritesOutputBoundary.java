package use_case.load_favourites;

import use_case.favourites.FavouritesOutputData;

/**
 * The output boundary for the Load Favourites Use Case.
 */
public interface LoadFavouritesOutputBoundary {

    /**
     * Prepares the success view for the Load Favourites Use Case.
     * @param outputData the favourites
     */
    void prepareSuccessView(FavouritesOutputData outputData);
}
