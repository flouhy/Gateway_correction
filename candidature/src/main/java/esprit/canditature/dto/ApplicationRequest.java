package esprit.canditature.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO de requête pour la création d'une candidature.
 */
public record ApplicationRequest(
        @NotNull(message = "L'identifiant du candidat est obligatoire")
        Long candidateId,

        @NotNull(message = "L'identifiant du job est obligatoire")
        Long jobId,

        @NotBlank(message = "La motivation est obligatoire")
        @Size(max = 1000, message = "La motivation ne doit pas dépasser 1000 caractères")
        String motivation,

        LocalDate applicationDate
) {
}
