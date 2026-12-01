package use_case.edit_profile;

import java.util.List;

import use_case.profile_shared.IntoleranceInputData;

/**
 * Carries the loaded profile's name and the selections to tick in the checklist.
 */
public class EditProfileLoadResult {

    private final String profileName;
    private final List<IntoleranceInputData> intolerances;

    public EditProfileLoadResult(String profileName, List<IntoleranceInputData> intolerances) {
        this.profileName = profileName;
        this.intolerances = intolerances;
    }

    public String getProfileName() {
        return profileName;
    }

    public List<IntoleranceInputData> getIntolerances() {
        return intolerances;
    }
}
