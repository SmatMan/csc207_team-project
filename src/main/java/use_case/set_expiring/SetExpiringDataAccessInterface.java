package use_case.set_expiring;

import entity.Pantry;

/**
 * DAO interface for the Set Expiring Use Case.
 */
public interface SetExpiringDataAccessInterface {

    /**
     * Returns the user's pantry.
     * @return the user's pantry
     */
    Pantry getPantry();

    /**
     * Saves the user's pantry, including which ingredients are expiring.
     * @param pantry the pantry to save
     */
    void save(Pantry pantry);
}
