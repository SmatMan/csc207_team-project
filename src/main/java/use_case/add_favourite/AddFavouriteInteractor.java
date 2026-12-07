package use_case.add_favourite;

import entity.FavouriteList;
import use_case.favourites.FavouriteRecipeData;
import use_case.favourites.FavouritesOutputData;
import use_case.favourites.FavouritesStorageException;

/**
 * The Add Favourite Use Case: adds a recipe to the user's favourites.
 */
public final class AddFavouriteInteractor implements AddFavouriteInputBoundary {
    private final AddFavouriteDataAccessInterface favouritesDataAccessObject;
    private final AddFavouriteOutputBoundary favouritesPresenter;

    public AddFavouriteInteractor(AddFavouriteDataAccessInterface dataAccess,
                                  AddFavouriteOutputBoundary outputBoundary) {
        this.favouritesDataAccessObject = dataAccess;
        this.favouritesPresenter = outputBoundary;
    }

    @Override
    public void execute(AddFavouriteInputData inputData) {
        final int recipeId = inputData.getRecipeId();
        final String name = inputData.getRecipeName();
        if (recipeId <= 0 || name == null || name.isBlank()) {
            favouritesPresenter.prepareFailView("That recipe can't be added to your favourites.");
            return;
        }

        final FavouriteList favourites = favouritesDataAccessObject.getFavouriteList();
        if (!favourites.addRecipeId(recipeId)) {
            favouritesPresenter.prepareFailView("\"" + name.trim() + "\" is already in your favourites.");
            return;
        }

        try {
            favouritesDataAccessObject.saveRecipeDetails(
                    new FavouriteRecipeData(recipeId, name, inputData.getImageUrl()));
            favouritesDataAccessObject.save(favourites);
        }
        catch (FavouritesStorageException ex) {
            // The list is shared, so undo the change; otherwise it would look saved when it isn't.
            favourites.removeRecipeId(recipeId);
            favouritesPresenter.prepareFailView("Saving failed. Try again.");
            return;
        }
        favouritesPresenter.prepareSuccessView(new FavouritesOutputData(favouritesDataAccessObject.getFavourites()));
    }
}
