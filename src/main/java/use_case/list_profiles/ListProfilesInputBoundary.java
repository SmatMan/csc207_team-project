package use_case.list_profiles;

/**
 * Accepts requests for the saved profile names.
 */
public interface ListProfilesInputBoundary {

    /**
     * Gets the names for the picker in display order.
     */
    void execute();
}
