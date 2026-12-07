package data_access;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import entity.FavouriteList;
import use_case.add_favourite.AddFavouriteDataAccessInterface;
import use_case.favourites.FavouriteRecipeData;
import use_case.favourites.FavouritesStorageException;
import use_case.load_favourites.LoadFavouritesDataAccessInterface;
import use_case.remove_favourite.RemoveFavouriteDataAccessInterface;

/**
 * Keeps the favourites in memory only. Used by tests and demos.
 */
public class InMemoryFavouritesDataAccessObject implements LoadFavouritesDataAccessInterface,
                                                           AddFavouriteDataAccessInterface,
                                                           RemoveFavouriteDataAccessInterface {
    private FavouriteList favourites = new FavouriteList();
    private final Map<Integer, FavouriteRecipeData> details = new HashMap<>();

    @Override
    public FavouriteList getFavouriteList() {
        return favourites;
    }

    @Override
    public void saveRecipeDetails(FavouriteRecipeData recipe) {
        details.put(recipe.getId(), recipe);
    }

    @Override
    public void save(FavouriteList userFavourites) throws FavouritesStorageException {
        this.favourites = userFavourites;
    }

    @Override
    public List<FavouriteRecipeData> getFavourites() {
        final List<FavouriteRecipeData> result = new ArrayList<>();
        for (int recipeId : favourites.getRecipeIds()) {
            final FavouriteRecipeData recipe = details.get(recipeId);
            // An id with no saved details can't be shown, so leave it out.
            if (recipe != null) {
                result.add(recipe);
            }
        }
        return result;
    }
}
