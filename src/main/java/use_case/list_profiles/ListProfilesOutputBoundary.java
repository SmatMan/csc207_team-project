package use_case.list_profiles;

import java.util.List;

/**
 * Sends the picker names to the presenter.
 */
public interface ListProfilesOutputBoundary {

    /**
     * Passes the sorted display names to the presenter.
     * @param profileNames every saved profile's name
     */
    void presentProfileList(List<String> profileNames);
}
