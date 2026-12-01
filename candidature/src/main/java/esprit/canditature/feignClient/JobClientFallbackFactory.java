package esprit.canditature.feignClient;

import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.exception.ServiceUnavailableException;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * Fallback Resilience4j pour le client Feign JOB lorsque le service JOB est indisponible.
 */
@Component
public class JobClientFallbackFactory implements FallbackFactory<JobClient> {

    private static final Logger log = LoggerFactory.getLogger(JobClientFallbackFactory.class);

    @Override
    public JobClient create(Throwable cause) {
        return id -> {
            if (cause instanceof ResourceNotFoundException notFound) {
                throw notFound;
            }
            if (cause instanceof FeignException.NotFound) {
                throw new ResourceNotFoundException("Offre d'emploi introuvable avec l'id : " + id);
            }
            log.warn("Fallback Resilience4j déclenché pour JOB (id={}) : {}", id, cause.getMessage());
            throw new ServiceUnavailableException(
                    "Le microservice JOB est temporairement indisponible : " + cause.getMessage()
            );
        };
    }
}
