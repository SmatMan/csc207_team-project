package use_case.profile_shared;

import java.util.List;

import entity.Intolerance;

/**
 * Supplies the categories and ingredients that profile submissions are checked against.
 * The app currently reads them from a bundled JSON file.
 */
public interface IntoleranceCatalogue {

    /**
     * Returns the categories available for selection.
     * @return the available intolerance categories
     */
    List<Intolerance> getAvailableIntolerances();
}
