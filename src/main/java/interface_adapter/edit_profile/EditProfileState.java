package interface_adapter.edit_profile;

import java.util.List;

import interface_adapter.IntoleranceOption;

/**
 * Holds the profile picker, loaded selections and latest feedback for the Edit Profile tab.
 * {@code loadedProfileName} starts as null and is cleared when loading fails or deletion succeeds.
 */
public class EditProfileState {

    private String loadedProfileName;
    private List<IntoleranceOption> loadedIntolerances;
    private List<String> profileNames = List.of();
    private String message;
    private boolean error;

    public String getLoadedProfileName() {
        return loadedProfileName;
    }

    public void setLoadedProfileName(String loadedProfileName) {
        this.loadedProfileName = loadedProfileName;
    }

    public List<IntoleranceOption> getLoadedIntolerances() {
        return loadedIntolerances;
    }

    public void setLoadedIntolerances(List<IntoleranceOption> loadedIntolerances) {
        this.loadedIntolerances = loadedIntolerances;
    }

    public List<String> getProfileNames() {
        return profileNames;
    }

    public void setProfileNames(List<String> profileNames) {
        this.profileNames = profileNames;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isError() {
        return error;
    }

    public void setError(boolean error) {
        this.error = error;
    }
}
