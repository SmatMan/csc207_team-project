package use_case.delete_profile;

import java.util.Locale;

import use_case.profile_shared.ProfileStorageException;

/**
 * Normalizes the submitted name, asks storage to delete it and reports the result.
 */
public class DeleteProfileInteractor implements DeleteProfileInputBoundary {

    private final DeleteProfileDataAccessInterface dataAccess;
    private final DeleteProfileOutputBoundary presenter;

    public DeleteProfileInteractor(DeleteProfileDataAccessInterface dataAccess, DeleteProfileOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteProfileInputData inputData) {
        final String name = inputData.getProfileName();
        if (name == null || name.isBlank()) {
            presenter.prepareFailView("Enter a profile name.");
            return;
        }
        final String trimmedName = name.trim();

        try {
            final boolean deleted = dataAccess.deleteIfExists(trimmedName.toLowerCase(Locale.ROOT));
            if (deleted) {
                presenter.prepareSuccessView(new DeleteProfileOutputData(trimmedName));
            }
            else {
                presenter.prepareFailView("No profile named \"" + trimmedName + "\".");
            }
        }
        catch (ProfileStorageException ex) {
            presenter.prepareFailView("Deleting failed. Try again.");
        }
    }
}
