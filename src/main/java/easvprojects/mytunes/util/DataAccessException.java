package easvprojects.mytunes.util;

/**
 * Thrown when a data access operation fails, e.g. a database read or write error.
 * Wraps the underlying cause with a message that describes what went wrong.
 */
public class DataAccessException extends Exception {

    /**
     * Creates an exception with a message and the underlying cause.
     *
     * @param message a description of the error
     * @param cause   the underlying exception, e.g. a SQLException
     */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
