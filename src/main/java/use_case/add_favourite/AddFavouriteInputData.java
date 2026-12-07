package use_case.add_favourite;

/**
 * The input data for the Add Favourite Use Case: the recipe to favourite.
 */
public final class AddFavouriteInputData {
    private final int recipeId;
    private final String recipeName;
    private final String imageUrl;

    public AddFavouriteInputData(int recipeId, String recipeName, String imageUrl) {
        this.recipeId = recipeId;
        this.recipeName = recipeName;
        this.imageUrl = imageUrl;
    }

    int getRecipeId() {
        return recipeId;
    }

    String getRecipeName() {
        return recipeName;
    }

    String getImageUrl() {
        return imageUrl;
    }
}
