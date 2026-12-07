package use_case.remove_favourite;

import java.util.List;

import entity.FavouriteList;
import use_case.favourites.FavouriteRecipeData;
import use_case.favourites.FavouritesStorageException;

/**
 * The data access interface for the Remove Favourite Use Case.
 */
public interface RemoveFavouriteDataAccessInterface {

    /**
     * Gets the user's favourites.
     * @return the favourite list
     */
    FavouriteList getFavouriteList();

    /**
     * Saves the favourites, together with the details of each recipe in them.
     * @param favourites the favourite list to save
     * @throws FavouritesStorageException if the favourites could not be saved
     */
    void save(FavouriteList favourites) throws FavouritesStorageException;

    /**
     * Gets every favourite with its details, in the order they were added.
     * @return the favourites
     */
    List<FavouriteRecipeData> getFavourites();
}
