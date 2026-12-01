package esprit.canditature.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Entité JPA représentant une candidature à une offre d'emploi.
 * Les références vers CANDIDAT et JOB sont stockées par identifiant uniquement.
 */
@Entity
@Table(
        name = "applications",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_application_candidate_job",
                columnNames = {"candidate_id", "job_id"}
        )
)
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @NotNull
    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @NotBlank
    @Column(length = 1000, nullable = false)
    private String motivation;

    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;

    public Application() {
    }

    public Application(Long candidateId, Long jobId, String motivation, LocalDate applicationDate) {
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.motivation = motivation;
        this.applicationDate = applicationDate != null ? applicationDate : LocalDate.now();
    }

    @PrePersist
    public void prePersist() {
        if (this.applicationDate == null) {
            this.applicationDate = LocalDate.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public String getMotivation() {
        return motivation;
    }

    public void setMotivation(String motivation) {
        this.motivation = motivation;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }
}
