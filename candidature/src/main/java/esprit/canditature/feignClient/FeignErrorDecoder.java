package esprit.canditature.feignClient;

import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.exception.ServiceUnavailableException;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

/**
 * Décodeur d'erreurs Feign personnalisé traduisant les statuts HTTP distants en exceptions métier.
 */
@Component
public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        return switch (response.status()) {
            case 400 -> new BadRequestException("Requête invalide auprès du service distant : " + methodKey);
            case 404 -> new ResourceNotFoundException("Ressource introuvable sur le service distant : " + methodKey);
            case 503 -> new ServiceUnavailableException("Service distant temporairement indisponible : " + methodKey);
            default -> defaultDecoder.decode(methodKey, response);
        };
    }
}
