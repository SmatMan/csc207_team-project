package use_case.delete_profile;

/**
 * Carries the name of the profile to delete.
 */
public class DeleteProfileInputData {

    private final String profileName;

    public DeleteProfileInputData(String profileName) {
        this.profileName = profileName;
    }

    public String getProfileName() {
        return profileName;
    }
}
