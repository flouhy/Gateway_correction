package esprit.canditature.dto;

import java.time.LocalDateTime;

/**
 * Format standardisé des réponses d'erreur JSON.
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
