package use_case.favourites;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A snapshot of the user's favourites, in the order they were added. All three favourites use cases
 * (load, add and remove) report their result with this.
 */
public final class FavouritesOutputData {
    private final List<FavouriteRecipeData> recipes;

    public FavouritesOutputData(List<FavouriteRecipeData> recipes) {
        this.recipes = Collections.unmodifiableList(new ArrayList<>(recipes));
    }

    public List<FavouriteRecipeData> getRecipes() {
        return recipes;
    }
}
