package ma.provinceberkane.cp_myProject.Component;

import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.*;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import ma.provinceberkane.cp_myProject._dto.launchPhase.Launching;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhase;
import ma.provinceberkane.cp_myProject._exception.ItemNotFoundException;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import static org.springframework.web.reactive.function.BodyInserters.fromValue;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class ComponentServiceImpl implements ComponentService {
    private final ServicesInstance servicesInstance;
    WebClient webClient = WebClient.create();

    @Override
    public Flux<Component> getAll() {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Component.class);
    }

//    @Override
//    public Mono<Component> save(Component component) {
//        return webClient.post()
//                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components")
//                .contentType(MediaType.APPLICATION_JSON)
//                .body(fromValue(component))
//                .retrieve()
//                .bodyToMono(Component.class);
//    }
@Override
public Mono<Component> saveOrUpdateComponent(Component component) {
    String baseUri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components";

    if (component.getId() != null) {

        return webClient.put()
                .uri(baseUri)
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(component))
                .retrieve()
                .bodyToMono(Component.class);
    } else {

        return webClient.post()
                .uri(baseUri)
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(component))
                .retrieve()
                .bodyToMono(Component.class);
    }
}



    @Override
    public Flux<Component> getByPlanningId(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components/by-planning-id/" + id;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(Component.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Mono<Component> getById(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components/by-id/" + id;

        return webClient.get()
                .uri(uri)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> {
                            if (clientResponse.statusCode().value() == 404) {
                                return Mono.error(new ItemNotFoundException("Component with ID " + id + " not found"));
                            }
                            if (clientResponse.statusCode().value() == 500) {
                                return Mono.error(new RuntimeException("Internal Server Error while fetching component with ID " + id));
                            }
                            return Mono.error(new RuntimeException("Unexpected error: " + clientResponse.statusCode()));
                        })
                .bodyToMono(Component.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Flux<String> getRegions() {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/provinces/regions";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(String.class);
    }

    @Override
    public Flux<Province> getProvinces(String region) {
        String baseUrl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/provinces";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);

        if (region != null && !region.isBlank()) {
            uriBuilder.queryParam("region", URLEncoder.encode(region, StandardCharsets.UTF_8));
        }

        String uri = uriBuilder.toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(Province.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Flux<Commune> getCommunesByProvinceId(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/communes/by-province-id/"+ id;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(Commune.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }
    
    public Mono<InfoCompte> getByUserId(String userId) {
        String uri = servicesInstance.getCommonServiceInstanceUri()+"/info-compte/"+userId;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(InfoCompte.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    public Mono<PlanningPhase> getPlanningPhaseById(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/by-id/" + id;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(PlanningPhase.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }
@Override
public Mono<PageSupport<ComponentDto>> getAll( String name,int page, int size) {
    return buildUri(page, size, name)
            .flatMap(this::retrieveRdvPage)
            .flatMap(this::mapAndFetchCommandements)
            .onErrorResume(e -> {

                System.err.println("Error during the process: " + e.getMessage());
                return Mono.empty();
            });
}

    private Mono<String> buildUri(int page, int size, String name) {
        String baseUrl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components/by-name";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("page", page)
                .queryParam("size", size);


        if (name != null && !name.isBlank()) {
            uriBuilder.queryParam("name", name);
        }


        return Mono.just(uriBuilder.toUriString());
    }

    private Mono<PageSupport<Component>> retrieveRdvPage(String uri) {
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<Component>>() {})
                .doOnError(e -> System.err.println("Error fetching the page: " + e.getMessage()));
    }

    private Mono<PageSupport<ComponentDto>> mapAndFetchCommandements(PageSupport<Component> pageSupport) {

        List<Mono<ComponentDto>> componentDtos = pageSupport.getContent().stream()
                .map(component -> getPlanningPhaseById(component.getPlanningPhase().getId())
                        .switchIfEmpty(Mono.error(new IllegalStateException("No PlanningPhase found for ID: " + component.getPlanningPhase().getId())))
                        .flatMap(planningPhase -> getByUserId(planningPhase.getCreatedByUserId())
                                .switchIfEmpty(Mono.error(new IllegalStateException("No User found for ID: " + planningPhase.getCreatedByUserId())))
                                .map(infoCompte -> new ComponentDto(
                                        component.getId(),
                                        component.getName(),
                                        infoCompte,
                                        component.getCommunes(),
                                        component.getDocumentName(),
                                        component.getPlanningPhase().getId()
                                ))
                        ))
                .collect(Collectors.toList());


        return Mono.zip(componentDtos, rdvRecords -> {
            List<ComponentDto> records = Arrays.stream(rdvRecords)
                    .map(record -> (ComponentDto) record)
                    .collect(Collectors.toList());


            return new PageSupport<>(
                    records,
                    pageSupport.getNumber(),
                    pageSupport.getSize(),
                    pageSupport.getTotalElements()
            );
        });
    }


    @Override
    public Mono<EtatMarche> getEtatMarcheByComponentId(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/etat-marche/" + id;

        return webClient.get()
                .uri(uri)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> {
                            if (clientResponse.statusCode().value() == 404) {
                                return Mono.error(new ItemNotFoundException("Component with ID " + id + " not found"));
                            }
                            if (clientResponse.statusCode().value() == 500) {
                                return Mono.error(new RuntimeException("Internal Server Error while fetching component with ID " + id));
                            }
                            return Mono.error(new RuntimeException("Unexpected error: " + clientResponse.statusCode()));
                        })
                .bodyToMono(EtatMarche.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Mono<EtatMarche> saveEtatMarche(EtatMarche etatMarche) {
        return webClient.post()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/etat-marche")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(etatMarche))
                .retrieve()
                .bodyToMono(EtatMarche.class);
    }

    /**
     * Get all components with their associated lots and phase information.
     * This fetches components and enriches them with lot data and phase status.
     * Supports advanced filtering by sector, region, commune, year, program, partner, and MOA/MOD.
     * Also supports search by both component name (intitulé) and lot numbMarch (N° du marché).
     */
    @Override
    public Mono<PageSupport<ComponentWithLotsDto>> getAllComponentsWithLots(String name, int page, int size,
            String sectorId, String regionName, String communeName, Integer year,
            String programId, String partnerId, String projectManagerId, String moaModType) {
        
        // Check if any filters are applied
        boolean hasFilters = (sectorId != null && !sectorId.isEmpty()) ||
                            (regionName != null && !regionName.isEmpty()) ||
                            (communeName != null && !communeName.isEmpty()) ||
                            (year != null) ||
                            (programId != null && !programId.isEmpty()) ||
                            (partnerId != null && !partnerId.isEmpty()) ||
                            (projectManagerId != null && !projectManagerId.isEmpty());
        
        if (hasFilters) {
            // Use filtered endpoint from planning service
            return buildUriForFilteredComponents(page, size, name, sectorId, regionName, communeName, 
                    year, programId, partnerId, projectManagerId, moaModType)
                    .flatMap(this::retrieveFilteredComponentsPage)
                    .flatMap(this::enrichComponentsWithLotsAndPhases)
                    .onErrorResume(e -> {
                        System.err.println("Error during getAllComponentsWithLots (filtered): " + e.getMessage());
                        e.printStackTrace();
                        return Mono.just(new PageSupport<>(new ArrayList<>(), page, size, 0L));
                    });
        } else if (name != null && !name.isBlank()) {
            // Search term provided - search by both component name and N° du marché
            return searchComponentsByNameOrNumbMarch(name, page, size)
                    .flatMap(this::enrichComponentsWithLotsAndPhases)
                    .onErrorResume(e -> {
                        System.err.println("Error during search: " + e.getMessage());
                        e.printStackTrace();
                        return Mono.just(new PageSupport<>(new ArrayList<>(), page, size, 0L));
                    });
        } else {
            // No filters and no search - use standard component retrieval
            return buildUriForComponentsWithLots(page, size, name)
                    .flatMap(this::retrieveComponentsPage)
                    .flatMap(this::enrichComponentsWithLotsAndPhases)
                    .onErrorResume(e -> {
                        System.err.println("Error during getAllComponentsWithLots: " + e.getMessage());
                        e.printStackTrace();
                        return Mono.just(new PageSupport<>(new ArrayList<>(), page, size, 0L));
                    });
        }
    }
    
    /**
     * Search components by both component name (intitulé) and lot numbMarch (N° du marché).
     * This combines results from:
     * 1. Components matching the search term by name
     * 2. Components that have lots matching the search term by numbMarch
     */
    private Mono<PageSupport<Component>> searchComponentsByNameOrNumbMarch(String searchTerm, int page, int size) {
        String decodedTerm = java.net.URLDecoder.decode(searchTerm, StandardCharsets.UTF_8);
        
        System.out.println("🔍 Searching for: " + decodedTerm);
        
        // First, get components matching by name
        Mono<List<Component>> componentsByName = buildUriForComponentsWithLots(0, 1000, searchTerm)
                .flatMap(this::retrieveComponentsPage)
                .map(pageResult -> pageResult.getContent() != null ? pageResult.getContent() : new ArrayList<Component>())
                .doOnNext(list -> System.out.println("📋 Components by name: " + list.size()));
        
        // Second, search lots by numbMarch and get their component IDs (reactive approach)
        Mono<List<String>> componentIdsByNumbMarch = searchLotsByNumbMarch(decodedTerm)
                .doOnNext(lots -> System.out.println("📦 Lots found by numbMarch: " + lots.size()))
                .flatMap(lots -> {
                    if (lots.isEmpty()) {
                        return Mono.just(new ArrayList<String>());
                    }
                    // Get unique launching IDs from lots
                    List<String> launchingIds = lots.stream()
                            .map(Lot::getLaunchingId)
                            .filter(id -> id != null && !id.isEmpty())
                            .distinct()
                            .collect(Collectors.toList());
                    
                    System.out.println("🚀 Launching IDs to fetch: " + launchingIds);
                    
                    if (launchingIds.isEmpty()) {
                        return Mono.just(new ArrayList<String>());
                    }
                    
                    // Fetch all launchings and extract component IDs
                    return Flux.fromIterable(launchingIds)
                            .flatMap(this::getComponentIdFromLaunchingReactive)
                            .filter(id -> id != null && !id.isEmpty())
                            .distinct()
                            .collectList()
                            .doOnNext(ids -> System.out.println("🎯 Component IDs from lots: " + ids));
                })
                .onErrorResume(e -> {
                    System.err.println("❌ Error searching lots by numbMarch: " + e.getMessage());
                    e.printStackTrace();
                    return Mono.just(new ArrayList<>());
                });
        
        // Combine results
        return Mono.zip(componentsByName, componentIdsByNumbMarch)
                .flatMap(tuple -> {
                    List<Component> byName = tuple.getT1();
                    List<String> componentIds = tuple.getT2();
                    
                    System.out.println("🔗 Combining: " + byName.size() + " by name + " + componentIds.size() + " by numbMarch");
                    
                    // Create a set of component IDs from name search
                    java.util.Set<String> existingIds = byName.stream()
                            .map(Component::getId)
                            .collect(java.util.stream.Collectors.toSet());
                    
                    // Find component IDs from lot search that are not already in the name search results
                    List<String> additionalIds = componentIds.stream()
                            .filter(id -> !existingIds.contains(id))
                            .collect(Collectors.toList());
                    
                    System.out.println("➕ Additional IDs to fetch: " + additionalIds);
                    
                    if (additionalIds.isEmpty() && byName.isEmpty()) {
                        // Try fetching by component IDs directly if name search returned nothing
                        if (!componentIds.isEmpty()) {
                            return fetchComponentsByIds(componentIds)
                                    .flatMap(components -> paginateComponents(components, page, size));
                        }
                        return paginateComponents(byName, page, size);
                    }
                    
                    if (additionalIds.isEmpty()) {
                        // No additional components from lot search, just paginate name results
                        return paginateComponents(byName, page, size);
                    }
                    
                    // Fetch the additional components by their IDs
                    return fetchComponentsByIds(additionalIds)
                            .map(additionalComponents -> {
                                // Combine all components
                                List<Component> allComponents = new ArrayList<>(byName);
                                allComponents.addAll(additionalComponents);
                                
                                // Remove duplicates
                                java.util.Map<String, Component> uniqueMap = new java.util.LinkedHashMap<>();
                                for (Component c : allComponents) {
                                    if (c.getId() != null && !uniqueMap.containsKey(c.getId())) {
                                        uniqueMap.put(c.getId(), c);
                                    }
                                }
                                
                                return new ArrayList<>(uniqueMap.values());
                            })
                            .flatMap(allComponents -> paginateComponents(allComponents, page, size));
                });
    }
    
    /**
     * Search lots by numbMarch (N° du marché)
     */
    private Mono<List<Lot>> searchLotsByNumbMarch(String searchTerm) {
        String url = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/search-by-numb-march?term=" 
                + URLEncoder.encode(searchTerm, StandardCharsets.UTF_8);
        
        System.out.println("🔎 Calling lot search: " + url);
        
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToFlux(Lot.class)
                .collectList()
                .doOnNext(lots -> System.out.println("✅ Lot search returned: " + lots.size() + " lots"))
                .onErrorResume(e -> {
                    System.err.println("❌ Error searching lots by numbMarch: " + e.getMessage());
                    return Mono.just(new ArrayList<>());
                });
    }
    
    /**
     * Get component ID from launching ID (reactive version)
     */
    private Mono<String> getComponentIdFromLaunchingReactive(String launchingId) {
        if (launchingId == null || launchingId.isEmpty()) {
            return Mono.just("");
        }
        
        String url = servicesInstance.getLaunchingServiceInstanceUri() + "/launching/" + launchingId;
        System.out.println("🔗 Fetching launching: " + url);
        
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(Launching.class)
                .map(launching -> {
                    String componentId = launching != null ? launching.getComponentId() : "";
                    System.out.println("✅ Got componentId: " + componentId + " from launching: " + launchingId);
                    return componentId != null ? componentId : "";
                })
                .onErrorResume(e -> {
                    System.err.println("❌ Error getting componentId from launching " + launchingId + ": " + e.getMessage());
                    return Mono.just("");
                });
    }
    
    /**
     * Get component ID from lot by looking up the launching's component ID (blocking version - legacy)
     */
    private String getComponentIdFromLot(Lot lot) {
        if (lot == null || lot.getLaunchingId() == null) {
            return null;
        }
        // The lot has a launchingId, we need to get the componentId from the launching
        try {
            String url = servicesInstance.getLaunchingServiceInstanceUri() + "/launching/" + lot.getLaunchingId();
            Launching launching = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(Launching.class)
                    .block();
            return launching != null ? launching.getComponentId() : null;
        } catch (Exception e) {
            System.err.println("Error getting component ID from lot: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Fetch components by their IDs
     */
    private Mono<List<Component>> fetchComponentsByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return Mono.just(new ArrayList<>());
        }
        
        String idsParam = String.join(",", ids);
        String url = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components/by-list-id/" + idsParam;
        
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToFlux(Component.class)
                .collectList()
                .onErrorResume(e -> {
                    System.err.println("Error fetching components by IDs: " + e.getMessage());
                    return Mono.just(new ArrayList<>());
                });
    }
    
    /**
     * Paginate a list of components
     */
    private Mono<PageSupport<Component>> paginateComponents(List<Component> components, int page, int size) {
        int totalElements = components.size();
        int start = page * size;
        int end = Math.min(start + size, totalElements);
        
        List<Component> pageContent;
        if (start >= totalElements) {
            pageContent = new ArrayList<>();
        } else {
            pageContent = components.subList(start, end);
        }
        
        return Mono.just(new PageSupport<>(pageContent, page, size, (long) totalElements));
    }
    
    private Mono<String> buildUriForFilteredComponents(int page, int size, String name, 
            String sectorId, String regionName, String communeName, Integer year,
            String programId, String partnerId, String projectManagerId, String moaModType) {
        
        String baseUrl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components/filtered";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("page", page)
                .queryParam("size", size);
        
        if (name != null && !name.isBlank()) {
            uriBuilder.queryParam("name", URLEncoder.encode(name, StandardCharsets.UTF_8));
        }
        if (sectorId != null && !sectorId.isEmpty()) {
            uriBuilder.queryParam("sectorId", sectorId);
        }
        if (regionName != null && !regionName.isEmpty()) {
            uriBuilder.queryParam("regionName", URLEncoder.encode(regionName, StandardCharsets.UTF_8));
        }
        if (communeName != null && !communeName.isEmpty()) {
            uriBuilder.queryParam("communeName", URLEncoder.encode(communeName, StandardCharsets.UTF_8));
        }
        if (year != null) {
            uriBuilder.queryParam("year", year);
        }
        if (programId != null && !programId.isEmpty()) {
            uriBuilder.queryParam("programId", programId);
        }
        if (partnerId != null && !partnerId.isEmpty()) {
            uriBuilder.queryParam("partnerId", partnerId);
        }
        if (projectManagerId != null && !projectManagerId.isEmpty()) {
            uriBuilder.queryParam("projectManagerId", projectManagerId);
            if (moaModType != null && !moaModType.isEmpty()) {
                uriBuilder.queryParam("moaModType", moaModType);
            }
        }
        
        return Mono.just(uriBuilder.toUriString());
    }
    
    private Mono<PageSupport<Component>> retrieveFilteredComponentsPage(String uri) {
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<Component>>() {})
                .doOnError(e -> System.err.println("Error fetching filtered components: " + e.getMessage()));
    }

    private Mono<String> buildUriForComponentsWithLots(int page, int size, String name) {
        String baseUrl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components/by-name";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("page", page)
                .queryParam("size", size);

        if (name != null && !name.isBlank()) {
            uriBuilder.queryParam("name", name);
        }

        return Mono.just(uriBuilder.toUriString());
    }

    private Mono<PageSupport<Component>> retrieveComponentsPage(String uri) {
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<Component>>() {})
                .doOnError(e -> System.err.println("Error fetching components page: " + e.getMessage()));
    }

    private Mono<PageSupport<ComponentWithLotsDto>> enrichComponentsWithLotsAndPhases(PageSupport<Component> pageSupport) {
        if (pageSupport.getContent() == null || pageSupport.getContent().isEmpty()) {
            return Mono.just(new PageSupport<>(new ArrayList<>(), pageSupport.getNumber(), pageSupport.getSize(), 0L));
        }

        List<Mono<ComponentWithLotsDto>> enrichedDtos = pageSupport.getContent().stream()
                .map(this::enrichComponentWithLotsAndPhase)
                .collect(Collectors.toList());

        return Mono.zip(enrichedDtos, results -> {
            List<ComponentWithLotsDto> dtos = Arrays.stream(results)
                    .map(result -> (ComponentWithLotsDto) result)
                    .collect(Collectors.toList());

            return new PageSupport<>(
                    dtos,
                    pageSupport.getNumber(),
                    pageSupport.getSize(),
                    pageSupport.getTotalElements()
            );
        });
    }

    private Mono<ComponentWithLotsDto> enrichComponentWithLotsAndPhase(Component component) {
        // Get planning phase for user info
        Mono<InfoCompte> infoCompteMono = getPlanningPhaseById(component.getPlanningPhase().getId())
                .flatMap(planningPhase -> getByUserId(planningPhase.getCreatedByUserId()))
                .onErrorResume(e -> {
                    System.err.println("Error getting user info for component " + component.getId() + ": " + e.getMessage());
                    return Mono.just(new InfoCompte());
                });

        // Get lots for this component
        Mono<List<Lot>> lotsMono = getLotsByComponentId(component.getId())
                .collectList()
                .onErrorResume(e -> {
                    System.err.println("Error getting lots for component " + component.getId() + ": " + e.getMessage());
                    return Mono.just(new ArrayList<>());
                });

        return Mono.zip(infoCompteMono, lotsMono)
                .flatMap(tuple -> {
                    InfoCompte infoCompte = tuple.getT1();
                    List<Lot> lots = tuple.getT2();

                    // If there are lots, get the phase for each lot
                    if (lots.isEmpty()) {
                        // No lots - component is in planning/study phase
                        ComponentWithLotsDto dto = createDtoWithoutLots(component, infoCompte);
                        return Mono.just(dto);
                    } else {
                        // Has lots - get phase info for each lot
                        return enrichDtoWithLotPhases(component, infoCompte, lots);
                    }
                });
    }

    private Flux<Lot> getLotsByComponentId(String componentId) {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/launching/by-component-id/" + componentId;

        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(Launching.class)
                .flatMapMany(launching -> {
                    String lotsUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/find-by-launching/" + launching.getId();
                    return webClient.get()
                            .uri(lotsUrl)
                            .retrieve()
                            .bodyToFlux(Lot.class);
                })
                .onErrorResume(e -> {
                    // No launching found - component not yet launched
                    return Flux.empty();
                });
    }

    private ComponentWithLotsDto createDtoWithoutLots(Component component, InfoCompte infoCompte) {
        ComponentWithLotsDto dto = new ComponentWithLotsDto();
        dto.setId(component.getId());
        dto.setName(component.getName());
        dto.setInfoCompte(infoCompte);
        dto.setCommunes(component.getCommunes());
        dto.setDocumentName(component.getDocumentName());
        dto.setPlanningId(component.getPlanningPhase().getId());
        dto.setLots(new ArrayList<>());
        dto.setLotCount(0);
        dto.setLastPhase("Programmation"); // Default phase for components without lots
        dto.setPhaseStatus("NOT_LAUNCHED");
        return dto;
    }

    private Mono<ComponentWithLotsDto> enrichDtoWithLotPhases(Component component, InfoCompte infoCompte, List<Lot> lots) {
        // Get phase for each lot
        List<Mono<ComponentWithLotsDto.LotSummary>> lotSummaryMonos = lots.stream()
                .map(lot -> getLastPhaseForLot(lot.getId())
                        .map(phase -> new ComponentWithLotsDto.LotSummary(
                                lot.getId(),
                                lot.getTitled(),
                                lot.getNumberLot(),
                                lot.getNumbMarch(),
                                phase
                        ))
                        .onErrorResume(e -> Mono.just(new ComponentWithLotsDto.LotSummary(
                                lot.getId(),
                                lot.getTitled(),
                                lot.getNumberLot(),
                                lot.getNumbMarch(),
                                "Lancement"
                        ))))
                .collect(Collectors.toList());

        return Flux.merge(lotSummaryMonos)
                .collectList()
                .map(lotSummaries -> {
                    ComponentWithLotsDto dto = new ComponentWithLotsDto();
                    dto.setId(component.getId());
                    dto.setName(component.getName());
                    dto.setInfoCompte(infoCompte);
                    dto.setCommunes(component.getCommunes());
                    dto.setDocumentName(component.getDocumentName());
                    dto.setPlanningId(component.getPlanningPhase().getId());
                    dto.setLots(lotSummaries);
                    dto.setLotCount(lotSummaries.size());

                    // Use first lot's info for display (or aggregate if multiple lots)
                    if (!lotSummaries.isEmpty()) {
                        ComponentWithLotsDto.LotSummary firstLot = lotSummaries.get(0);
                        dto.setNumbMarch(firstLot.getNumbMarch());
                        dto.setTitled(firstLot.getTitled());
                        
                        // Determine the most advanced phase among all lots
                        String mostAdvancedPhase = determineMostAdvancedPhase(lotSummaries);
                        dto.setLastPhase(mostAdvancedPhase);
                        dto.setPhaseStatus("LAUNCHED");
                    }

                    return dto;
                });
    }

    private Mono<String> getLastPhaseForLot(String lotId) {
        // Check if following-up exists for this lot using the correct endpoint
        String url = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/following-up/if-exist-by-lot-id/" + lotId;

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(Boolean.class)
                .flatMap(existsFollowingUp -> {
                    if (Boolean.TRUE.equals(existsFollowingUp)) {
                        return Mono.just("Suivi");
                    } else {
                        return Mono.just("Lancement");
                    }
                })
                .onErrorResume(e -> Mono.just("Lancement"));
    }

    private String determineMostAdvancedPhase(List<ComponentWithLotsDto.LotSummary> lotSummaries) {
        // Phase priority: Suivi > Lancement > Étude > Programmation
        boolean hasSuivi = lotSummaries.stream().anyMatch(lot -> "Suivi".equals(lot.getLastPhase()));
        if (hasSuivi) {
            return "Suivi";
        }
        return "Lancement";
    }

}
