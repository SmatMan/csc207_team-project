package use_case.profile_shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds the submitted name and selections for both create and edit. The values
 * are stored as submitted so the use case can validate them.
 */
public class ProfileSubmissionData {

    private final String profileName;
    private final List<IntoleranceInputData> intolerances;

    /**
     * Captures the profile name and the selected categories and ingredients.
     * @param profileName the name the user typed
     * @param intolerances the categories selected, each with its selected ingredients
     */
    public ProfileSubmissionData(String profileName, List<IntoleranceInputData> intolerances) {
        this.profileName = profileName;
        // Keep an immutable copy of the submitted categories.
        this.intolerances = Collections.unmodifiableList(new ArrayList<>(intolerances));
    }

    public String getProfileName() {
        return profileName;
    }

    public List<IntoleranceInputData> getIntolerances() {
        return intolerances;
    }
}
