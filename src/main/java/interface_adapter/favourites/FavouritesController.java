package interface_adapter.favourites;

import use_case.add_favourite.AddFavouriteInputBoundary;
import use_case.add_favourite.AddFavouriteInputData;
import use_case.load_favourites.LoadFavouritesInputBoundary;
import use_case.remove_favourite.RemoveFavouriteInputBoundary;
import use_case.remove_favourite.RemoveFavouriteInputData;

/**
 * What the views call to work with the favourites. The result arrives through the
 * {@link FavouritesViewModel}, not as a return value.
 */
public final class FavouritesController {
    private final LoadFavouritesInputBoundary loadFavouritesInteractor;
    private final AddFavouriteInputBoundary addFavouriteInteractor;
    private final RemoveFavouriteInputBoundary removeFavouriteInteractor;

    public FavouritesController(LoadFavouritesInputBoundary loadFavourites,
                                AddFavouriteInputBoundary addFavourite,
                                RemoveFavouriteInputBoundary removeFavourite) {
        this.loadFavouritesInteractor = loadFavourites;
        this.addFavouriteInteractor = addFavourite;
        this.removeFavouriteInteractor = removeFavourite;
    }

    /**
     * Loads the saved favourites into the view model.
     */
    public void loadFavourites() {
        loadFavouritesInteractor.execute();
    }

    /**
     * Adds a recipe to the favourites.
     * @param recipeId the recipe's id
     * @param recipeName the recipe's title, shown on the favourites screen
     * @param imageUrl the recipe's picture, shown on the favourites screen
     */
    public void addFavourite(int recipeId, String recipeName, String imageUrl) {
        addFavouriteInteractor.execute(new AddFavouriteInputData(recipeId, recipeName, imageUrl));
    }

    /**
     * Removes a recipe from the favourites.
     * @param recipeId the recipe's id
     */
    public void removeFavourite(int recipeId) {
        removeFavouriteInteractor.execute(new RemoveFavouriteInputData(recipeId));
    }
}
