package use_case.profile_shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Carries the saved profile's display name and saved selections to the presenter
 * after a successful create or edit.
 */
public class ProfileResultData {

    private final String profileName;
    private final List<IntoleranceInputData> intolerances;

    public ProfileResultData(String profileName) {
        this(profileName, List.of());
    }

    public ProfileResultData(String profileName, List<IntoleranceInputData> intolerances) {
        this.profileName = profileName;
        this.intolerances = Collections.unmodifiableList(new ArrayList<>(intolerances));
    }

    public String getProfileName() {
        return profileName;
    }

    public List<IntoleranceInputData> getIntolerances() {
        return intolerances;
    }
}
