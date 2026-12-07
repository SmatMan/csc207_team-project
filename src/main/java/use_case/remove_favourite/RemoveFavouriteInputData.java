package use_case.remove_favourite;

/**
 * The input data for the Remove Favourite Use Case: the recipe to remove from the favourites.
 */
public final class RemoveFavouriteInputData {
    private final int recipeId;

    public RemoveFavouriteInputData(int recipeId) {
        this.recipeId = recipeId;
    }

    int getRecipeId() {
        return recipeId;
    }
}
