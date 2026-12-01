package use_case.delete_profile;

/**
 * Accepts requests to delete saved profiles.
 */
public interface DeleteProfileInputBoundary {

    /**
     * Uses the submitted name to find and delete a saved profile.
     * @param inputData the profile name to delete
     */
    void execute(DeleteProfileInputData inputData);
}
