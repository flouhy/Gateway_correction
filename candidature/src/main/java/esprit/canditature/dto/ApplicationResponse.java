package esprit.canditature.dto;

import java.time.LocalDate;

/**
 * DTO de réponse enrichi contenant la candidature ainsi que les détails du candidat et du job.
 */
public record ApplicationResponse(
        Long id,
        Long candidateId,
        Long jobId,
        String motivation,
        LocalDate applicationDate,
        Candidate candidate,
        JobDto job
) {
}
