package esprit.canditature.exception;

/**
 * Exception métier levée lors d'une requête invalide (ex. date dans le futur) (400).
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
