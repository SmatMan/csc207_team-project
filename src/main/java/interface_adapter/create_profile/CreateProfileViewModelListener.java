package interface_adapter.create_profile;

/**
 * Receives updates when the Profile tab's state changes.
 */
public interface CreateProfileViewModelListener {

    /**
     * Called after the presenter updates the state. Read the latest values from the view model.
     */
    void stateChanged();
}
