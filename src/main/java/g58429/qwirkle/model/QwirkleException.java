package g58429.qwirkle.model;

/**
 * Exception class specific to Qwirkle game.
 */
public class QwirkleException extends RuntimeException {
    /**
     * Constructs a new QwirkleException with the specified detail message.
     *
     * @param message The detail message.
     */
    public QwirkleException(String message) {
        super(message);
    }

    /**
     * Constructs a new QwirkleException with the specified detail message and cause.
     *
     * @param message The detail message.
     * @param cause   The cause of the exception.
     */
    public QwirkleException(String message, Throwable cause) {
        super(message, cause);
    }
}