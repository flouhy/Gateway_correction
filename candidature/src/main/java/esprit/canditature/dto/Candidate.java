package esprit.canditature.dto;

/**
 * DTO représentant un candidat renvoyé par le microservice CANDIDAT.
 */
public record Candidate(
        Long id,
        String firstname,
        String lastname,
        String email,
        Address address
) {
}
