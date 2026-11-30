package interface_adapter.create_profile;

/**
 * Holds the last created profile name and any error. The Profile tab displays
 * the error first when both are present.
 */
public class CreateProfileState {

    private String createdProfileName;
    private String error;

    public String getCreatedProfileName() {
        return createdProfileName;
    }

    public void setCreatedProfileName(String createdProfileName) {
        this.createdProfileName = createdProfileName;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
