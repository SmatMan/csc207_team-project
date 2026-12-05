package interface_adapter.edit_profile;

import java.util.List;
import java.util.Map;

import interface_adapter.IntoleranceOption;
import interface_adapter.ProfileAdapterHelper;
import use_case.delete_profile.DeleteProfileInputBoundary;
import use_case.delete_profile.DeleteProfileInputData;
import use_case.edit_profile.EditProfileInputBoundary;
import use_case.list_profiles.ListProfilesInputBoundary;
import use_case.profile_shared.IntoleranceCatalogue;
import use_case.profile_shared.ProfileSubmissionData;

/**
 * Connects the Edit Profile tab to listing, loading, saving and deleting profiles.
 */
public class EditProfileController {

    private final EditProfileInputBoundary editProfileUseCaseInteractor;
    private final DeleteProfileInputBoundary deleteProfileUseCaseInteractor;
    private final ListProfilesInputBoundary listProfilesUseCaseInteractor;
    private final IntoleranceCatalogue catalogue;

    public EditProfileController(EditProfileInputBoundary editProfileUseCaseInteractor,
                                  DeleteProfileInputBoundary deleteProfileUseCaseInteractor,
                                  ListProfilesInputBoundary listProfilesUseCaseInteractor,
                                  IntoleranceCatalogue catalogue) {
        this.editProfileUseCaseInteractor = editProfileUseCaseInteractor;
        this.deleteProfileUseCaseInteractor = deleteProfileUseCaseInteractor;
        this.listProfilesUseCaseInteractor = listProfilesUseCaseInteractor;
        this.catalogue = catalogue;
    }

    /**
     * Returns the categories and ingredient names for the checklist.
     * @return the available intolerance categories
     */
    public List<IntoleranceOption> getAvailableIntolerances() {
        return ProfileAdapterHelper.toOptions(catalogue);
    }

    /**
     * Loads the saved names for the profile picker.
     */
    public void listProfiles() {
        listProfilesUseCaseInteractor.execute();
    }

    /**
     * Loads the profile selected in the picker.
     * @param profileName the profile to load
     */
    public void loadProfile(String profileName) {
        editProfileUseCaseInteractor.loadProfile(profileName);
    }

    /**
     * Converts checked ingredients into {@link IntoleranceInputData} and submits
     * the new selections for the existing profile.
     * @param profileName the profile being edited
     * @param selectionsByCategory each ticked category's name, mapped to its ticked ingredient names
     */
    public void saveEdits(String profileName, Map<String, List<String>> selectionsByCategory) {
        editProfileUseCaseInteractor.editProfile(
                new ProfileSubmissionData(profileName, ProfileAdapterHelper.toInputData(selectionsByCategory)));
    }

    /**
     * Requests deletion of the selected profile.
     * @param profileName the profile to delete
     */
    public void deleteProfile(String profileName) {
        deleteProfileUseCaseInteractor.execute(new DeleteProfileInputData(profileName));
    }
}
