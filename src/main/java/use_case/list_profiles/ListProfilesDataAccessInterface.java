package use_case.list_profiles;

import java.util.List;

/**
 * Reads the saved profile names from storage.
 */
public interface ListProfilesDataAccessInterface {

    /**
     * Returns the stored display names. The caller can sort them for display.
     * @return every saved profile's name
     */
    List<String> listProfileNames();
}
