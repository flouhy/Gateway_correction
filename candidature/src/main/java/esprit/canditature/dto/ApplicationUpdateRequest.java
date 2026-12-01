package esprit.canditature.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO de requête pour la mise à jour de la motivation ou de la date d'une candidature.
 */
public record ApplicationUpdateRequest(
        @Size(max = 1000, message = "La motivation ne doit pas dépasser 1000 caractères")
        String motivation,

        LocalDate applicationDate
) {
}
