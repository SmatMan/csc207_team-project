package interface_adapter.create_profile;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the Profile tab's state. The presenter calls {@code notifyStateChanged()}
 * after updating it so the panel can refresh.
 */
public class CreateProfileViewModel {

    public static final String VIEW_NAME = "create profile";

    private final List<CreateProfileViewModelListener> listeners = new ArrayList<>();

    private CreateProfileState state = new CreateProfileState();

    public CreateProfileState getState() {
        return this.state;
    }

    public void setState(CreateProfileState state) {
        this.state = state;
    }

    public void addListener(CreateProfileViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (CreateProfileViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
