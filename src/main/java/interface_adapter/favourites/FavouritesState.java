package interface_adapter.favourites;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * What the views need to show the favourites: the favourited recipes in the order they were added,
 * which recipe ids are favourites (for a filled or empty heart), and the latest error, if any.
 */
public final class FavouritesState {
    private List<Item> recipes = new ArrayList<>();
    private final Set<Integer> favouriteIds = new HashSet<>();
    private String error;

    public List<Item> getRecipes() {
        return recipes;
    }

    /**
     * Whether a recipe is in the favourites, for example to fill in its heart.
     * @param recipeId the recipe id
     * @return true if the recipe is a favourite
     */
    public boolean isFavourite(int recipeId) {
        return favouriteIds.contains(recipeId);
    }

    /**
     * The latest error message, such as "already in your favourites".
     * @return the message, or null if the last action worked
     */
    public String getError() {
        return error;
    }

    public void setRecipes(List<Item> newRecipes) {
        this.recipes = Collections.unmodifiableList(new ArrayList<>(newRecipes));
        favouriteIds.clear();
        for (Item item : newRecipes) {
            favouriteIds.add(item.getId());
        }
    }

    public void setError(String message) {
        this.error = message;
    }

    /**
     * One favourited recipe, ready to show.
     */
    public static final class Item {
        private final int id;
        private final String name;
        private final String imageUrl;

        public Item(int id, String name, String imageUrl) {
            this.id = id;
            this.name = name;
            this.imageUrl = imageUrl;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getImageUrl() {
            return imageUrl;
        }
    }
}
