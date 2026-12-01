package esprit.canditature.exception;

/**
 * Exception métier levée en cas de conflit (job indisponible ou candidature en double) (409).
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
