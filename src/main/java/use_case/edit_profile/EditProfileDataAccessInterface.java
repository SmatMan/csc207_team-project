package use_case.edit_profile;

import entity.UserProfile;
import use_case.profile_shared.ProfileStorageException;

/**
 * Reads and replaces profiles by their existing storage keys. Creation uses
 * {@link use_case.create_profile.CreateProfileDataAccessInterface}, and the picker
 * gets saved names through {@link use_case.list_profiles.ListProfilesDataAccessInterface}.
 */
public interface EditProfileDataAccessInterface {

    /**
     * Looks up the profile by its normalized name.
     * @param normalizedName the profile name, lowercased with {@link java.util.Locale#ROOT}
     * @return the saved profile, or null
     */
    UserProfile getByNormalizedName(String normalizedName);

    /**
     * Replaces the existing profile at this storage key.
     * @param normalizedName the profile name, lowercased with {@link java.util.Locale#ROOT}
     * @param profile the new profile to save in its place
     * @return true if a profile with that name existed and was replaced, false if not
     * @throws ProfileStorageException if the save fails
     */
    boolean replace(String normalizedName, UserProfile profile) throws ProfileStorageException;
}
