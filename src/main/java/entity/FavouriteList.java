package entity;

/**
 * The recipes the user has favourited. The app keeps one of these, always called "Favourites".
 */
public class FavouriteList extends RecipeList {

    public static final String NAME = "Favourites";

    public FavouriteList() {
        super(NAME);
    }
}
