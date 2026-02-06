package ma.provinceberkane.cp_myProject.InfoEntrepriseCompte;

import ma.provinceberkane.cp_myProject._dto.InfoEntrepriseCompte.InfoEntrepriseCompte;
import reactor.core.publisher.Mono;

public interface InfoEntrepriseCompteService {
    Mono<InfoEntrepriseCompte> getInfoEntrepriseCompte(String idUser);
}
