package ma.provinceberkane.cp_myProject.ficheTechnique;

import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class FicheTechniqueServiceImpl implements  FicheTechniqueService {
    private  final ServicesInstance servicesInstance;
    WebClient webClient = WebClient.create();
    @Override
    public Mono<Object> getFicheTechniqueDto(String id) {

        String baseUrl = servicesInstance.getCommonServiceInstanceUri() + "/fiche-technique/"+id;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        String uri = uriBuilder.toUriString();
        return webClient.get().uri(uri).retrieve().bodyToMono(Object.class);// Log the error
    }
}
