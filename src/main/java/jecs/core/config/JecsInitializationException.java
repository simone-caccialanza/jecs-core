package jecs.core.config;

/**
 * Raised when ECS bootstrap fails during configuration or component registration.
 */
public class JecsInitializationException extends RuntimeException {

    public JecsInitializationException(String message) {
        super(message);
    }

    public JecsInitializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
