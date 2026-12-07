package use_case.remove_favourite;

import entity.FavouriteList;
import use_case.favourites.FavouritesOutputData;
import use_case.favourites.FavouritesStorageException;

/**
 * The Remove Favourite Use Case: takes a recipe out of the user's favourites.
 */
public final class RemoveFavouriteInteractor implements RemoveFavouriteInputBoundary {
    private final RemoveFavouriteDataAccessInterface favouritesDataAccessObject;
    private final RemoveFavouriteOutputBoundary favouritesPresenter;

    public RemoveFavouriteInteractor(RemoveFavouriteDataAccessInterface dataAccess,
                                     RemoveFavouriteOutputBoundary outputBoundary) {
        this.favouritesDataAccessObject = dataAccess;
        this.favouritesPresenter = outputBoundary;
    }

    @Override
    public void execute(RemoveFavouriteInputData inputData) {
        final int recipeId = inputData.getRecipeId();
        if (recipeId <= 0) {
            favouritesPresenter.prepareFailView("No recipe was chosen.");
            return;
        }

        final FavouriteList favourites = favouritesDataAccessObject.getFavouriteList();
        if (!favourites.removeRecipeId(recipeId)) {
            favouritesPresenter.prepareFailView("That recipe isn't in your favourites.");
            return;
        }

        try {
            favouritesDataAccessObject.save(favourites);
        }
        catch (FavouritesStorageException ex) {
            // The list is shared, so put the recipe back (at the end of the list).
            favourites.addRecipeId(recipeId);
            favouritesPresenter.prepareFailView("Saving failed. Try again.");
            return;
        }
        favouritesPresenter.prepareSuccessView(new FavouritesOutputData(favouritesDataAccessObject.getFavourites()));
    }
}
