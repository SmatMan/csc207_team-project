package use_case.delete_profile;

/**
 * Receives the outcome of a profile deletion.
 */
public interface DeleteProfileOutputBoundary {

    /**
     * Confirms the profile was removed from storage.
     * @param outputData the deleted profile's name
     */
    void prepareSuccessView(DeleteProfileOutputData outputData);

    /**
     * Passes the deletion error to the presenter.
     * @param message a message describing why, suitable for display
     */
    void prepareFailView(String message);
}
