package use_case.create_profile;

import java.util.List;
import java.util.Locale;

import entity.Ingredient;
import entity.Intolerance;
import entity.UserProfile;
import use_case.profile_shared.IntoleranceCatalogue;
import use_case.profile_shared.IntoleranceSelectionValidator;
import use_case.profile_shared.ProfileResultData;
import use_case.profile_shared.ProfileStorageException;
import use_case.profile_shared.ProfileSubmissionData;

/**
 * Validates a new profile, builds a {@code UserProfile} and asks storage to save it.
 * The catalogue, storage and presenter are supplied through interfaces.
 */
public class CreateProfileInteractor implements CreateProfileInputBoundary {

    private final IntoleranceCatalogue catalogue;
    private final CreateProfileDataAccessInterface dataAccess;
    private final CreateProfileOutputBoundary presenter;

    public CreateProfileInteractor(IntoleranceCatalogue catalogue, CreateProfileDataAccessInterface dataAccess,
                                    CreateProfileOutputBoundary presenter) {
        this.catalogue = catalogue;
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ProfileSubmissionData inputData) {
        // Reject blank names before checking the selections.
        final String name = inputData.getProfileName();
        if (name == null || name.isBlank()) {
            presenter.prepareFailView("Enter a profile name.");
            return;
        }
        final String trimmedName = name.trim();

        // Validate the selected ingredients against the catalogue.
        // If validation fails, show its message and skip the save.
        final List<Intolerance> intolerances;
        try {
            intolerances = IntoleranceSelectionValidator.buildIntolerances(catalogue, inputData.getIntolerances());
        }
        catch (IllegalArgumentException ex) {
            presenter.prepareFailView(ex.getMessage());
            return;
        }

        // A new profile starts with no exclusions.
        // Mark each checked ingredient as excluded.
        final UserProfile profile = new UserProfile(trimmedName, intolerances);
        for (Intolerance intolerance : intolerances) {
            for (Ingredient ingredient : intolerance.getIngredients()) {
                profile.exclude(ingredient);
            }
        }

        // Use a lowercase storage key so "Home" and "home" count as the same name.
        // Keep the user's capitalization in the confirmation.
        final String normalizedName = trimmedName.toLowerCase(Locale.ROOT);
        try {
            final boolean saved = dataAccess.saveIfNameAvailable(normalizedName, profile);
            if (saved) {
                presenter.prepareSuccessView(new ProfileResultData(profile.getName()));
            }
            else {
                presenter.prepareFailView("That name is taken. Choose another name.");
            }
        }
        catch (ProfileStorageException ex) {
            presenter.prepareFailView("Saving failed. Try saving again.");
        }
    }

}
