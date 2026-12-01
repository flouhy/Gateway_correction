package esprit.canditature.dto;

/**
 * DTO représentant l'adresse d'un candidat renvoyée par le microservice CANDIDAT.
 */
public record Address(
        Long id,
        String street,
        String houseNumber,
        String zipCode,
        Long candidateId
) {
}
