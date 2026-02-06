package ma.provinceberkane.cp_myProject.InfoCompte;


import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus;
import reactor.core.publisher.Mono;

public interface InfoCompteService {


        Mono<String> getByAdministrationAndProvinceAndRole(String province, String administration, RoleStatus role);
        Mono<String> getByProvinceAndRole(String province, RoleStatus role);
    }
