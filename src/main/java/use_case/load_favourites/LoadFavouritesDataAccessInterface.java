package use_case.load_favourites;

import java.util.List;

import use_case.favourites.FavouriteRecipeData;

/**
 * The data access interface for the Load Favourites Use Case.
 */
public interface LoadFavouritesDataAccessInterface {

    /**
     * Gets every favourite with its details, in the order they were added.
     * @return the favourites
     */
    List<FavouriteRecipeData> getFavourites();
}
