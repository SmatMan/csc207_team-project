package interface_adapter.create_profile;

import use_case.create_profile.CreateProfileOutputBoundary;
import use_case.profile_shared.ProfileResultData;

/**
 * Updates the view model with the creation result and notifies its listeners.
 */
public class CreateProfilePresenter implements CreateProfileOutputBoundary {

    private final CreateProfileViewModel createProfileViewModel;

    public CreateProfilePresenter(CreateProfileViewModel createProfileViewModel) {
        this.createProfileViewModel = createProfileViewModel;
    }

    @Override
    public void prepareSuccessView(ProfileResultData outputData) {
        final CreateProfileState state = createProfileViewModel.getState();
        state.setCreatedProfileName(outputData.getProfileName());
        // Clear the previous error so the new confirmation can show.
        state.setError(null);
        createProfileViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        final CreateProfileState state = createProfileViewModel.getState();
        state.setError(message);
        createProfileViewModel.notifyStateChanged();
    }
}
