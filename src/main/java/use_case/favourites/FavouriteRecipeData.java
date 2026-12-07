package use_case.favourites;

/**
 * What the app remembers about a favourited recipe so it can be shown again later:
 * its id, its title and its picture. Plain data, shared by the favourites use cases.
 */
public final class FavouriteRecipeData {
    private final int id;
    private final String name;
    private final String imageUrl;

    public FavouriteRecipeData(int id, String name, String imageUrl) {
        if (id <= 0) {
            throw new IllegalArgumentException("Recipe id must be positive");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Recipe name cannot be empty");
        }
        this.id = id;
        this.name = name.trim();
        this.imageUrl = imageUrl == null ? "" : imageUrl;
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

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FavouriteRecipeData)) {
            return false;
        }
        final FavouriteRecipeData that = (FavouriteRecipeData) other;
        return id == that.id && name.equals(that.name) && imageUrl.equals(that.imageUrl);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * Integer.hashCode(id) + name.hashCode()) + imageUrl.hashCode();
    }
}
