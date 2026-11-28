package use_case.edit_profile;

import use_case.profile_shared.ProfileResultData;

/**
 * Receives the outcomes of loading and saving a profile.
 */
public interface EditProfileOutputBoundary {

    /**
     * Passes the saved exclusions to the presenter for display.
     * @param result the loaded profile's name and selections
     */
    void presentLoadedProfile(EditProfileLoadResult result);

    /**
     * Passes the reason the profile could not be loaded to the presenter.
     * @param message a message describing why, suitable for display
     */
    void prepareLoadFailView(String message);

    /**
     * Confirms the revised selections were saved.
     * @param outputData the edited profile's name
     */
    void prepareSuccessView(ProfileResultData outputData);

    /**
     * Passes the save error to the presenter.
     * @param message a message describing why, suitable for display
     */
    void prepareFailView(String message);
}
