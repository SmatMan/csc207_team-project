package use_case.load_favourites;

import use_case.favourites.FavouritesOutputData;

/**
 * The Load Favourites Use Case: reports the user's saved favourites.
 */
public final class LoadFavouritesInteractor implements LoadFavouritesInputBoundary {
    private final LoadFavouritesDataAccessInterface favouritesDataAccessObject;
    private final LoadFavouritesOutputBoundary favouritesPresenter;

    public LoadFavouritesInteractor(LoadFavouritesDataAccessInterface dataAccess,
                                    LoadFavouritesOutputBoundary outputBoundary) {
        this.favouritesDataAccessObject = dataAccess;
        this.favouritesPresenter = outputBoundary;
    }

    @Override
    public void execute() {
        favouritesPresenter.prepareSuccessView(new FavouritesOutputData(favouritesDataAccessObject.getFavourites()));
    }
}
