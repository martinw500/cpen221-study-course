package practice.specs;

/**
 * Thrown when a string is not a valid time. It extends Exception and not
 * RuntimeException, so it is checked: a caller must catch it or declare it.
 * Do not change this file.
 */
public class BadTimeException extends Exception {
    public BadTimeException(String message) {
        super(message);
    }

    public BadTimeException(String message, Throwable cause) {
        super(message, cause);
    }
}
