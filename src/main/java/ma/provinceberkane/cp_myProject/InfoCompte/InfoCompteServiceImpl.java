package ma.provinceberkane.cp_myProject.InfoCompte;

import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;


@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class InfoCompteServiceImpl implements InfoCompteService {

    private final ServicesInstance servicesInstance;
    WebClient webClient = WebClient.create();



    @Override
    public Mono<String> getByAdministrationAndProvinceAndRole(String province, String administration, RoleStatus role) {
        String baseurl = servicesInstance.getCommonServiceInstanceUri() + "/info-compte/by-administration-and-province-and-role";

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                .queryParam("province", province)
                .queryParam("administration", administration)
                .queryParam("role", role);
        String uri = uriBuilder.toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(InfoCompte.class)
                .flatMap(infoCompte -> {
                    List<String> userIds = Collections.singletonList(infoCompte.getUserId());
                    if (userIds == null || userIds.isEmpty()) {
                        return Flux.empty();
                    }
                    return Flux.fromIterable(userIds);
                })
                .collectList()
                .map(userIds -> String.join(",", userIds))
                .onErrorResume(error -> {

                    System.err.println("Erreur lors de l'appel à l'API distante : " + error.getMessage());
                    return Mono.just("");
                });
    }

    @Override
    public Mono<String> getByProvinceAndRole(String province, RoleStatus role) {
        String baseurl = servicesInstance.getCommonServiceInstanceUri() + "/info-compte/by-province-role";


        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                .queryParam("province", province)
                .queryParam("role", role);
        String uri = uriBuilder.toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(InfoCompte.class)
                .flatMap(infoCompte -> {

                    List<String> userIds = Collections.singletonList(infoCompte.getUserId());
                    if (userIds == null || userIds.isEmpty()) {
                        return Flux.empty();
                    }
                    return Flux.fromIterable(userIds);
                })
                .collectList()
                .map(userIds -> String.join(",", userIds))
                .onErrorResume(error -> {

                    System.err.println("Erreur lors de l'appel à l'API distante : " + error.getMessage());
                    return Mono.just("");
                });
    }


}


