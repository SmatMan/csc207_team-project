package use_case.profile_shared;

/**
 * Carries the saved profile's display name to the presenter after a successful
 * create or edit. The presenter uses it in the confirmation.
 */
public class ProfileResultData {

    private final String profileName;

    public ProfileResultData(String profileName) {
        this.profileName = profileName;
    }

    public String getProfileName() {
        return profileName;
    }
}
