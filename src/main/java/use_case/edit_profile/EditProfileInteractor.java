package use_case.edit_profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import entity.Ingredient;
import entity.Intolerance;
import entity.UserProfile;
import use_case.profile_shared.IntoleranceCatalogue;
import use_case.profile_shared.IntoleranceInputData;
import use_case.profile_shared.IntoleranceSelectionValidator;
import use_case.profile_shared.ProfileResultData;
import use_case.profile_shared.ProfileStorageException;
import use_case.profile_shared.ProfileSubmissionData;

/**
 * Loads saved exclusions for the checklist and replaces them on save. Both
 * create and edit validate selections through {@link IntoleranceSelectionValidator}.
 * The submitted name identifies the entry to replace.
 */
public class EditProfileInteractor implements EditProfileInputBoundary {

    private final IntoleranceCatalogue catalogue;
    private final EditProfileDataAccessInterface dataAccess;
    private final EditProfileOutputBoundary presenter;

    public EditProfileInteractor(IntoleranceCatalogue catalogue, EditProfileDataAccessInterface dataAccess,
                                  EditProfileOutputBoundary presenter) {
        this.catalogue = catalogue;
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void loadProfile(String profileName) {
        final String normalizedName = normalize(profileName);
        if (normalizedName == null) {
            presenter.prepareLoadFailView("Enter a profile name.");
            return;
        }

        final UserProfile profile = dataAccess.getByNormalizedName(normalizedName);
        if (profile == null) {
            presenter.prepareLoadFailView("No profile named \"" + profileName.trim() + "\".");
            return;
        }

        final List<IntoleranceInputData> intolerances = new ArrayList<>();
        for (Intolerance intolerance : profile.getIntolerances()) {
            final List<String> excludedNames = new ArrayList<>();
            for (Ingredient ingredient : intolerance.getIngredients()) {
                if (profile.isExcluded(ingredient)) {
                    excludedNames.add(ingredient.getName());
                }
            }
            if (!excludedNames.isEmpty()) {
                intolerances.add(new IntoleranceInputData(intolerance.getName(), excludedNames));
            }
        }
        presenter.presentLoadedProfile(new EditProfileLoadResult(profile.getName(), intolerances));
    }

    @Override
    public void editProfile(ProfileSubmissionData inputData) {
        final String normalizedName = normalize(inputData.getProfileName());
        if (normalizedName == null) {
            presenter.prepareFailView("Enter a profile name.");
            return;
        }

        final List<Intolerance> intolerances;
        try {
            intolerances = IntoleranceSelectionValidator.buildIntolerances(catalogue, inputData.getIntolerances());
        }
        catch (IllegalArgumentException ex) {
            presenter.prepareFailView(ex.getMessage());
            return;
        }

        final UserProfile profile = new UserProfile(inputData.getProfileName().trim(), intolerances);
        for (Intolerance intolerance : intolerances) {
            for (Ingredient ingredient : intolerance.getIngredients()) {
                profile.exclude(ingredient);
            }
        }

        try {
            final boolean replaced = dataAccess.replace(normalizedName, profile);
            if (replaced) {
                presenter.prepareSuccessView(new ProfileResultData(profile.getName()));
            }
            else {
                presenter.prepareFailView("That profile no longer exists. Try loading it again.");
            }
        }
        catch (ProfileStorageException ex) {
            presenter.prepareFailView("Saving failed. Try saving again.");
        }
    }

    // Trim and lowercase the name. A blank name gives null.
    private static String normalize(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
