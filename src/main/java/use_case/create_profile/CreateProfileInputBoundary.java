package use_case.create_profile;

import use_case.profile_shared.ProfileSubmissionData;

/**
 * The controller calls this boundary to submit a new profile to the interactor.
 */
public interface CreateProfileInputBoundary {

    /**
     * Validates the submission and saves the profile if it passes.
     * @param inputData the submitted name and category selections
     */
    void execute(ProfileSubmissionData inputData);
}
