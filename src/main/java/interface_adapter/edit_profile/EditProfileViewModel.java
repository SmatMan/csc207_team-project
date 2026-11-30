package interface_adapter.edit_profile;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the Edit Profile tab's state and notifies the panel when it changes.
 */
public class EditProfileViewModel {

    public static final String VIEW_NAME = "edit profile";

    private final List<EditProfileViewModelListener> listeners = new ArrayList<>();

    private EditProfileState state = new EditProfileState();

    public EditProfileState getState() {
        return this.state;
    }

    public void setState(EditProfileState state) {
        this.state = state;
    }

    public void addListener(EditProfileViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (EditProfileViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
