package exceptions;

/**
 * Framework-level unchecked exception.
 *
 * <p>Thrown whenever an unrecoverable error occurs within the automation framework
 * itself — for example, an unsupported browser type, a missing configuration key,
 * or a WebDriver initialisation failure.</p>
 *
 * <p>Extends {@link RuntimeException} so callers are not forced to declare or
 * catch it, keeping test code clean.</p>
 */
public class FrameworkException extends RuntimeException {

    /**
     * Constructs a new {@code FrameworkException} with the given detail message.
     *
     * @param message human-readable description of the failure
     */
    public FrameworkException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code FrameworkException} wrapping an underlying cause.
     *
     * @param message human-readable description of the failure
     * @param cause   the original exception that triggered this failure
     */
    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
