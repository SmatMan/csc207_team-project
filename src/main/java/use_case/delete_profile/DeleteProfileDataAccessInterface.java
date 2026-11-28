package use_case.delete_profile;

import use_case.profile_shared.ProfileStorageException;

/**
 * Storage contract for removing a saved profile.
 */
public interface DeleteProfileDataAccessInterface {

    /**
     * Removes the profile stored under the normalized name, if present.
     * @param normalizedName the profile name, lowercased with {@link java.util.Locale#ROOT}
     * @return true if a profile existed and was deleted, false if there was none
     * @throws ProfileStorageException if the delete fails
     */
    boolean deleteIfExists(String normalizedName) throws ProfileStorageException;
}
