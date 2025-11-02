package se223.contra.model.utilities;

/**
 * A custom exception class for the "Exception Handling" rubric item.
 * This is thrown by the AssetManager if a required asset cannot be loaded.
 */
public class AssetLoadException extends Exception {

    /**
     * Constructs a new AssetLoadException with the specified detail message.
     * @param message the detail message.
     */
    public AssetLoadException(String message) {
        super(message);
    }

    /**
     * Constructs a new AssetLoadException with the specified detail message and cause.
     * @param message the detail message.
     * @param cause the cause of the exception.
     */
    public AssetLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
