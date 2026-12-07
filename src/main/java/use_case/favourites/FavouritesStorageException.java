package use_case.favourites;

/**
 * A checked exception for storage failures, such as a failed disk write.
 * The calling use case decides what message the user sees.
 */
public class FavouritesStorageException extends Exception {

    public FavouritesStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
