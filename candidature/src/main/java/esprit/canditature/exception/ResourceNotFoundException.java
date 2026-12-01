package esprit.canditature.exception;

/**
 * Exception métier levée lorsqu'une ressource (candidat, job ou candidature) est introuvable (404).
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
