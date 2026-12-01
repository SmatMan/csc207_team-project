package use_case.create_profile;

import entity.UserProfile;
import use_case.profile_shared.ProfileStorageException;

/**
 * Defines how the create-profile interactor saves a profile, regardless of where
 * the profiles are stored.
 */
public interface CreateProfileDataAccessInterface {

    /**
     * Checks whether the name is available and saves the profile in one operation.
     * @param normalizedName the profile name, lowercased with {@link java.util.Locale#ROOT}
     * @param profile the profile to save
     * @return true if the profile was saved, false if the name was already taken
     * @throws ProfileStorageException if the save fails for a reason other than the name
     */
    boolean saveIfNameAvailable(String normalizedName, UserProfile profile) throws ProfileStorageException;
}
