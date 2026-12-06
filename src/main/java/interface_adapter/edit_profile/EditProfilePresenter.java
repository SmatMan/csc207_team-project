package interface_adapter.edit_profile;

import java.util.ArrayList;
import java.util.List;

import interface_adapter.IntoleranceOption;
import use_case.delete_profile.DeleteProfileOutputBoundary;
import use_case.delete_profile.DeleteProfileOutputData;
import use_case.edit_profile.EditProfileLoadResult;
import use_case.edit_profile.EditProfileOutputBoundary;
import use_case.list_profiles.ListProfilesOutputBoundary;
import use_case.profile_shared.IntoleranceInputData;
import use_case.profile_shared.ProfileResultData;

/**
 * Sends edit, delete and list results to the view model for the Edit Profile tab.
 */
public class EditProfilePresenter implements EditProfileOutputBoundary, DeleteProfileOutputBoundary,
                                              ListProfilesOutputBoundary {

    private final EditProfileViewModel editProfileViewModel;

    public EditProfilePresenter(EditProfileViewModel editProfileViewModel) {
        this.editProfileViewModel = editProfileViewModel;
    }

    @Override
    public void presentLoadedProfile(EditProfileLoadResult result) {
        final EditProfileState state = editProfileViewModel.getState();
        state.setLoadedProfileName(result.getProfileName());
        state.setLoadedIntolerances(toOptions(result.getIntolerances()));
        state.setMessage(null);
        state.setError(false);
        editProfileViewModel.notifyStateChanged();
    }

    @Override
    public void presentProfileList(List<String> profileNames) {
        final EditProfileState state = editProfileViewModel.getState();
        state.setProfileNames(profileNames);
        editProfileViewModel.notifyStateChanged();
    }

    @Override
    public void prepareLoadFailView(String message) {
        final EditProfileState state = editProfileViewModel.getState();
        state.setLoadedProfileName(null);
        state.setLoadedIntolerances(null);
        state.setMessage(message);
        state.setError(true);
        editProfileViewModel.notifyStateChanged();
    }

    @Override
    public void prepareSuccessView(ProfileResultData outputData) {
        final EditProfileState state = editProfileViewModel.getState();
        state.setLoadedIntolerances(toOptions(outputData.getIntolerances()));
        state.setMessage("Saved changes to \"" + outputData.getProfileName() + "\".");
        state.setError(false);
        editProfileViewModel.notifyStateChanged();
    }

    @Override
    public void prepareSuccessView(DeleteProfileOutputData outputData) {
        final EditProfileState state = editProfileViewModel.getState();
        state.setLoadedProfileName(null);
        state.setLoadedIntolerances(null);
        final List<String> remaining = new ArrayList<>();
        for (String name : state.getProfileNames()) {
            if (!name.equalsIgnoreCase(outputData.getProfileName())) {
                remaining.add(name);
            }
        }
        state.setProfileNames(remaining);
        state.setMessage("Deleted \"" + outputData.getProfileName() + "\".");
        state.setError(false);
        editProfileViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        final EditProfileState state = editProfileViewModel.getState();
        state.setMessage(message);
        state.setError(true);
        editProfileViewModel.notifyStateChanged();
    }

    // Convert the saved selections to the same type the checklist uses.
    // The panel can then tick the boxes using category and ingredient names.
    private static List<IntoleranceOption> toOptions(List<IntoleranceInputData> intolerances) {
        final List<IntoleranceOption> options = new ArrayList<>();
        for (IntoleranceInputData intolerance : intolerances) {
            options.add(new IntoleranceOption(intolerance.getCategoryName(), intolerance.getIngredientNames()));
        }
        return options;
    }
}
