package esprit.canditature.exception;

/**
 * Exception levée lorsqu'un microservice distant est indisponible (503).
 */
public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message) {
        super(message);
    }
}
