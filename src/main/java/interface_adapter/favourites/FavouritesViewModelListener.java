package interface_adapter.favourites;

/**
 * Listens for changes to the favourites view model.
 */
public interface FavouritesViewModelListener {

    /**
     * The favourites state was updated.
     */
    void stateChanged();
}
