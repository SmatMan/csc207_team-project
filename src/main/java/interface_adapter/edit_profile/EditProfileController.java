package interface_adapter.edit_profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entity.Intolerance;
import interface_adapter.IntoleranceOption;
import use_case.delete_profile.DeleteProfileInputBoundary;
import use_case.delete_profile.DeleteProfileInputData;
import use_case.edit_profile.EditProfileInputBoundary;
import use_case.list_profiles.ListProfilesInputBoundary;
import use_case.profile_shared.IntoleranceCatalogue;
import use_case.profile_shared.IntoleranceInputData;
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
        final List<IntoleranceOption> options = new ArrayList<>();
        for (Intolerance intolerance : catalogue.getAvailableIntolerances()) {
            final List<String> ingredientNames = new ArrayList<>();
            intolerance.getIngredients().forEach(ingredient -> ingredientNames.add(ingredient.getName()));
            options.add(new IntoleranceOption(intolerance.getName(), ingredientNames));
        }
        return options;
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
        final List<IntoleranceInputData> intolerances = new ArrayList<>();
        selectionsByCategory.forEach((category, ingredientNames) ->
                intolerances.add(new IntoleranceInputData(category, ingredientNames)));
        editProfileUseCaseInteractor.editProfile(new ProfileSubmissionData(profileName, intolerances));
    }

    /**
     * Requests deletion of the selected profile.
     * @param profileName the profile to delete
     */
    public void deleteProfile(String profileName) {
        deleteProfileUseCaseInteractor.execute(new DeleteProfileInputData(profileName));
    }
}
