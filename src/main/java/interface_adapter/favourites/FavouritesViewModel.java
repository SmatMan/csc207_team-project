package interface_adapter.favourites;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model for the favourites. Views add a listener and redraw when it fires.
 */
public final class FavouritesViewModel {
    public static final String VIEW_NAME = "favourites";

    private final List<FavouritesViewModelListener> listeners = new ArrayList<>();
    private FavouritesState state = new FavouritesState();

    public FavouritesState getState() {
        return this.state;
    }

    public void setState(FavouritesState newState) {
        this.state = newState;
    }

    public void addListener(FavouritesViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (FavouritesViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
