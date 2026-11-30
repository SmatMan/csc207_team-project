package use_case.delete_profile;

/**
 * Carries the deleted profile's name to the presenter.
 */
public class DeleteProfileOutputData {

    private final String profileName;

    public DeleteProfileOutputData(String profileName) {
        this.profileName = profileName;
    }

    public String getProfileName() {
        return profileName;
    }
}
