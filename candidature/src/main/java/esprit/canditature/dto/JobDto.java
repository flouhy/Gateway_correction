package esprit.canditature.dto;

import java.time.LocalDate;

/**
 * DTO représentant une offre d'emploi renvoyée par le microservice JOB.
 */
public record JobDto(
        Long id,
        String name,
        String description,
        boolean available,
        LocalDate date
) {
}
