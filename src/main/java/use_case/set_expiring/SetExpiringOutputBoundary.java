package use_case.set_expiring;

import use_case.pantry.PantryOutputData;

/**
 * The output boundary for the Set Expiring Use Case.
 */
public interface SetExpiringOutputBoundary {

    /**
     * Prepares the success view for the Set Expiring Use Case.
     * @param outputData the updated pantry snapshot
     */
    void prepareSuccessView(PantryOutputData outputData);

    /**
     * Prepares the failure view for the Set Expiring Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
