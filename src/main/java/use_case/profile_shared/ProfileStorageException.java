package use_case.profile_shared;

/**
 * A checked exception for storage failures, such as a failed disk write.
 * The calling use case decides what message the user sees.
 */
public class ProfileStorageException extends Exception {

    public ProfileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
