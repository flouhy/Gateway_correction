package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Service métier gérant les candidatures et les appels synchrones vers CANDIDAT et JOB.
 */
@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository applicationRepository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.applicationRepository = applicationRepository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    /**
     * Démonstration : récupère un candidat complet depuis le microservice CANDIDAT via Feign.
     */
    @Transactional(readOnly = true)
    public Candidate getCandidateById(Long id) {
        return candidatClient.findById(id);
    }

    /**
     * Liste les candidatures avec filtres optionnels sur candidateId et jobId.
     */
    @Transactional(readOnly = true)
    public List<Application> findAll(Long candidateId, Long jobId) {
        if (candidateId != null && jobId != null) {
            return applicationRepository.findByCandidateIdAndJobId(candidateId, jobId);
        }
        if (candidateId != null) {
            return applicationRepository.findByCandidateId(candidateId);
        }
        if (jobId != null) {
            return applicationRepository.findByJobId(jobId);
        }
        return applicationRepository.findAll();
    }

    /**
     * Récupère une candidature enrichie avec les détails du candidat et du job (2 appels Feign).
     */
    @Transactional(readOnly = true)
    public ApplicationResponse findByIdEnriched(Long id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable avec l'id : " + id));

        Candidate candidate = candidatClient.findById(application.getCandidateId());
        JobDto job = jobClient.findById(application.getJobId());

        return toResponse(application, candidate, job);
    }

    /**
     * Crée une candidature en appliquant les 5 règles métier.
     */
    public ApplicationResponse create(ApplicationRequest request) {
        // Règle 5 : applicationDate ne peut pas être dans le futur (400)
        LocalDate effectiveDate = request.applicationDate() != null ? request.applicationDate() : LocalDate.now();
        if (effectiveDate.isAfter(LocalDate.now())) {
            throw new BadRequestException("La date de candidature ne peut pas être dans le futur");
        }

        // Règle 1 : le candidat doit exister (404 sinon)
        Candidate candidate = candidatClient.findById(request.candidateId());
        if (candidate == null) {
            throw new ResourceNotFoundException("Candidat introuvable avec l'id : " + request.candidateId());
        }

        // Règle 2 : le job doit exister (404 sinon)
        JobDto job = jobClient.findById(request.jobId());
        if (job == null) {
            throw new ResourceNotFoundException("Offre d'emploi introuvable avec l'id : " + request.jobId());
        }

        // Règle 3 : le job doit être disponible (409 sinon)
        if (!job.available()) {
            throw new ConflictException("L'offre d'emploi " + request.jobId() + " n'est plus disponible");
        }

        // Règle 4 : unicité (candidateId, jobId) (409 sinon)
        if (applicationRepository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
            throw new ConflictException(
                    "Le candidat " + request.candidateId() + " a déjà postulé à l'offre " + request.jobId()
            );
        }

        Application application = new Application(
                request.candidateId(),
                request.jobId(),
                request.motivation(),
                effectiveDate
        );
        Application saved = applicationRepository.save(application);
        return toResponse(saved, candidate, job);
    }

    /**
     * Met à jour la motivation et/ou la date d'une candidature existante.
     */
    public Application update(Long id, ApplicationUpdateRequest request) {
        Application existing = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable avec l'id : " + id));

        if (request.motivation() != null) {
            if (request.motivation().isBlank()) {
                throw new BadRequestException("La motivation ne peut pas être vide");
            }
            existing.setMotivation(request.motivation());
        }

        if (request.applicationDate() != null) {
            if (request.applicationDate().isAfter(LocalDate.now())) {
                throw new BadRequestException("La date de candidature ne peut pas être dans le futur");
            }
            existing.setApplicationDate(request.applicationDate());
        }

        return applicationRepository.save(existing);
    }

    /**
     * Supprime une candidature existante.
     */
    public void delete(Long id) {
        if (!applicationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Candidature introuvable avec l'id : " + id);
        }
        applicationRepository.deleteById(id);
    }

    private ApplicationResponse toResponse(Application app, Candidate candidate, JobDto job) {
        return new ApplicationResponse(
                app.getId(),
                app.getCandidateId(),
                app.getJobId(),
                app.getMotivation(),
                app.getApplicationDate(),
                candidate,
                job
        );
    }
}
