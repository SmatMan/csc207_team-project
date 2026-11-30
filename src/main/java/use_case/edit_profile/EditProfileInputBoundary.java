package use_case.edit_profile;

import use_case.profile_shared.ProfileSubmissionData;

/**
 * Loads and saves the excluded ingredients for an existing profile. The name
 * identifies the profile and stays the same when selections change. The picker
 * lists profiles through {@link use_case.list_profiles.ListProfilesInputBoundary}.
 */
public interface EditProfileInputBoundary {

    /**
     * Loads the saved selections for the profile picked in the view.
     * @param profileName the profile to load
     */
    void loadProfile(String profileName);

    /**
     * Checks the new selections and replaces the saved profile if they are valid.
     * @param inputData the profile name and the new selections
     */
    void editProfile(ProfileSubmissionData inputData);
}
