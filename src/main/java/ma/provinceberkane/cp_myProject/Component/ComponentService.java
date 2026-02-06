package ma.provinceberkane.cp_myProject.Component;

import ma.provinceberkane.cp_myProject._dto.common.*;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ComponentService {
    Flux<Component> getAll();
    Mono<Component> saveOrUpdateComponent(Component component);
    Flux<Component> getByPlanningId(String id);
    Mono<Component> getById(String id);
    Flux<String> getRegions();
    Flux<Province> getProvinces(String region);
    Flux<Commune> getCommunesByProvinceId(String id);
    Mono<PageSupport<ComponentDto>> getAll(String name, int page, int size);

    Mono<EtatMarche> getEtatMarcheByComponentId(String id);

    Mono<EtatMarche> saveEtatMarche(EtatMarche etatMarche);
    
    /**
     * Get all components with their associated lots and phase information.
     * This is used for the "Liste des Marchés" page to display all components
     * with their current phase status, regardless of whether they have been launched.
     * 
     * @param name Filter by component name
     * @param page Page number
     * @param size Page size
     * @param sectorId Filter by sector ID
     * @param regionName Filter by region name
     * @param communeName Filter by commune name
     * @param year Filter by year
     * @param programId Filter by program ID
     * @param partnerId Filter by partner ID
     * @param projectManagerId Filter by project manager ID
     * @param moaModType MOA or MOD type filter
     * @return Paginated list of components with lots
     */
    Mono<PageSupport<ComponentWithLotsDto>> getAllComponentsWithLots(String name, int page, int size,
            String sectorId, String regionName, String communeName, Integer year,
            String programId, String partnerId, String projectManagerId, String moaModType);
}
