package esprit.canditature.controller;

import esprit.canditature.dto.ApplicationRequest;
import esprit.canditature.dto.ApplicationResponse;
import esprit.canditature.dto.ApplicationUpdateRequest;
import esprit.canditature.dto.Candidate;
import esprit.canditature.entity.Application;
import esprit.canditature.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Contrôleur REST exposant les endpoints du microservice candidature.
 */
@RestController
@RequestMapping("/mic3/candidature")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /**
     * Endpoint de démonstration : délègue à CANDIDAT via OpenFeign.
     */
    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable Long id) {
        return applicationService.getCandidateById(id);
    }

    /**
     * Liste les candidatures avec filtres optionnels (candidateId, jobId).
     */
    @GetMapping("/applications")
    public List<Application> findAll(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long jobId) {
        return applicationService.findAll(candidateId, jobId);
    }

    /**
     * Récupère une candidature enrichie avec les détails du candidat et du job.
     */
    @GetMapping("/applications/{id}")
    public ApplicationResponse findById(@PathVariable Long id) {
        return applicationService.findByIdEnriched(id);
    }

    /**
     * Crée une nouvelle candidature en appliquant les règles métier.
     */
    @PostMapping("/applications")
    public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody ApplicationRequest request) {
        ApplicationResponse created = applicationService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    /**
     * Modifie la motivation ou la date d'une candidature.
     */
    @PutMapping("/applications/{id}")
    public Application update(@PathVariable Long id, @Valid @RequestBody ApplicationUpdateRequest request) {
        return applicationService.update(id, request);
    }

    /**
     * Retire une candidature.
     */
    @DeleteMapping("/applications/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        applicationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
