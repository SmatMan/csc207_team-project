package interface_adapter.pantry;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Ingredients tab of the sidebar.
 */
public final class PantryViewModel {

    /** The name of this view. */
    public static final String VIEW_NAME = "pantry";

    /** Who is told when the state changes. */
    private final List<PantryViewModelListener> listeners = new ArrayList<>();

    /** The current state. */
    private PantryState state = new PantryState();

    /**
     * Returns the current state.
     * @return the state
     */
    public PantryState getState() {
        return this.state;
    }

    /**
     * Replaces the current state.
     * @param newState the new state
     */
    public void setState(final PantryState newState) {
        this.state = newState;
    }

    /**
     * Registers a listener to be told when the state changes.
     * @param listener the listener
     */
    public void addListener(final PantryViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state changed.
     */
    public void notifyStateChanged() {
        for (PantryViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
