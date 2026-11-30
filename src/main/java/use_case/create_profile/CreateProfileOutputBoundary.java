package use_case.create_profile;

import use_case.profile_shared.ProfileResultData;

/**
 * The presenter receives the result of a create-profile submission through this boundary.
 */
public interface CreateProfileOutputBoundary {

    /**
     * Confirms that the profile was saved.
     * @param outputData the created profile's name
     */
    void prepareSuccessView(ProfileResultData outputData);

    /**
     * Passes the reason the profile could not be created to the presenter.
     * @param message the reason, written so the user can read it directly
     */
    void prepareFailView(String message);
}
