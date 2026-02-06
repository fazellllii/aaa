package ma.provinceberkane.cp_myProject.InfoEntrepriseCompte;

import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.InfoEntrepriseCompte.InfoEntrepriseCompte;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class InfoEntrepriseCompteImpl implements  InfoEntrepriseCompteService {
    private final ServicesInstance servicesInstance;
    WebClient webClient = WebClient.create();
    @Override
    public Mono<InfoEntrepriseCompte> getInfoEntrepriseCompte(String idUser) {
        String baseurl = servicesInstance.getCommonServiceInstanceUri() + "/work_plan/"+idUser;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(InfoEntrepriseCompte.class);
    }
}
