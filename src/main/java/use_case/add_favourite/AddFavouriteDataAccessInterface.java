package use_case.add_favourite;

import java.util.List;

import entity.FavouriteList;
import use_case.favourites.FavouriteRecipeData;
import use_case.favourites.FavouritesStorageException;

/**
 * The data access interface for the Add Favourite Use Case.
 */
public interface AddFavouriteDataAccessInterface {

    /**
     * Gets the user's favourites.
     * @return the favourite list
     */
    FavouriteList getFavouriteList();

    /**
     * Remembers a recipe's title and picture so it can be shown later. This is only kept in memory until
     * {@link #save(FavouriteList)} is called.
     * @param recipe the recipe to remember
     */
    void saveRecipeDetails(FavouriteRecipeData recipe);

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
