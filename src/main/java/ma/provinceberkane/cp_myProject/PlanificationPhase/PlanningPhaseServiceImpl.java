package ma.provinceberkane.cp_myProject.PlanificationPhase;


import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject.InfoCompte.InfoCompteService;
import ma.provinceberkane.cp_myProject._dto.common.ComponentResponse;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhase;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhaseDto;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.PlanningPhaseResp;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.Reference;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.TriggerElement;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Sector;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.UnsupportedMediaTypeException;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import static ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus.Agent_Saisie;
import static org.springframework.web.reactive.function.BodyInserters.fromValue;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class PlanningPhaseServiceImpl implements PlanningPhaseService {
    private final ServicesInstance servicesInstance;
    private final InfoCompteService infoCompteService;

    WebClient webClient = WebClient.create();


    public Mono<Object> getAlllast(String user,String idea, int page, int size) {
        if(user==null){
            String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings";
            UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                .queryParam("page", page)
                .queryParam("size", size);

        if (idea != null && !idea.isEmpty()) {
            // Directly add the idea parameter. UriComponentsBuilder will encode it automatically.
            uriBuilder.queryParam("idea", idea);
        }

        String uri = uriBuilder.toUriString();
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Object.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));}
        else{
            String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/by-user";
            UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                    .queryParam("user", user)
                    .queryParam("page", page)
                    .queryParam("size", size);

            if (idea != null && !idea.isEmpty()) {
                // Directly add the idea parameter. UriComponentsBuilder will encode it automatically.
                uriBuilder.queryParam("idea", idea);
            }

            String uri = uriBuilder.toUriString();
            return webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .doOnError(e -> System.err.println("Error: " + e.getMessage()));
        }
    }

    @Override
    public Mono<PlanningPhase> getById(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/by-id/" + id;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(PlanningPhase.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Mono<Void> save(PlanningPhase planningPhase) {
        return webClient.post()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(planningPhase))
                .exchangeToMono(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return Mono.empty();
                    } else {
                        return response.bodyToMono(String.class)
                                .flatMap(errorMessage -> Mono.error(new RuntimeException("Error response: " + errorMessage)));
                    }
                }).onErrorResume(e -> {
                    System.err.println("Error occurred: " + e.getMessage());
                    return Mono.empty();
                }).then();
    }


    @Override
    public Flux<TriggerElement> getTriggerElements() {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/trigger-elements";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(TriggerElement.class);
    }


    @Override
    public Mono<TriggerElement> triggerElementSave(TriggerElement triggerElement) {
        return webClient.post()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/trigger-elements")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(triggerElement))
                .exchangeToMono(response -> {
                    if (response.headers().contentType().isPresent() &&
                            response.headers().contentType().get().isCompatibleWith(MediaType.APPLICATION_JSON)) {
                        return response.bodyToMono(TriggerElement.class);
                    } else if (response.statusCode().is2xxSuccessful()) {
                        return response.bodyToMono(String.class).flatMap(body -> {
                            if ("success".equals(body)) {
                                return Mono.just(new TriggerElement());
                            }
                            return Mono.error(new UnsupportedMediaTypeException("Unexpected response type: " + body));
                        });
                    } else {
                        return response.bodyToMono(String.class)
                                .flatMap(errorMessage -> Mono.error(new UnsupportedMediaTypeException("Unexpected response type: " + errorMessage)));
                    }
                });
    }

    @Override
    public Flux<Sector> getSectors() {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/sectors";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Sector.class);
    }


    public Mono<InfoCompte> getByUserId(String userId) {
        String uri = servicesInstance.getCommonServiceInstanceUri()+"/info-compte/"+userId;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(InfoCompte.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }



    @Override
    public Mono<PageSupport<PlanningPhaseDto>> getAll(String user,String idea, int page, int siz) {
        return buildUri( user, idea,  page,  siz)
                .flatMap(this::retrieveRdvPage)
                .flatMap(this::mapAndFetchCommandements)
                .onErrorResume(e -> {

                    System.err.println("Error during the process: " + e.getMessage());
                    return Mono.empty();
                });
    }

    private Mono<String> buildUri(String user,String idea, int page, int size) {
        if(user==null){
            String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings";
            UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                    .queryParam("page", page)
                    .queryParam("size", size);

            if (idea != null && !idea.isEmpty()) {

                uriBuilder.queryParam("idea", idea);
            }

            return Mono.just(uriBuilder.toUriString());
        }
        else{
            String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/by-user";
            UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                    .queryParam("user", user)
                    .queryParam("page", page)
                    .queryParam("size", size);

            if (idea != null && !idea.isEmpty()) {
                // Directly add the idea parameter. UriComponentsBuilder will encode it automatically.
                uriBuilder.queryParam("idea", idea);
            }

            return Mono.just(uriBuilder.toUriString());}


    }

    private Mono<PageSupport<PlanningPhase>> retrieveRdvPage(String uri) {
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<PlanningPhase>>() {})
                .doOnError(e -> System.err.println("Error fetching the page: " + e.getMessage()));
    }

    private Mono<PageSupport<PlanningPhaseDto>> mapAndFetchCommandements(PageSupport<PlanningPhase> pageSupport) {
        List<Mono<PlanningPhaseDto>> planningPhaseDto = pageSupport.getContent().stream()
                         .map(planningPhase -> getByUserId(planningPhase.getCreatedByUserId())
                                .switchIfEmpty(Mono.error(new IllegalStateException("No User found for ID: " + planningPhase.getCreatedByUserId())))
                                .map(infoCompte -> new PlanningPhaseDto(
                                        planningPhase.getId(),
                                        planningPhase.getIdea(),
                                        planningPhase.getObjective(),
                                        planningPhase.getPhaseStatus(),
                                        planningPhase.getConstraintIdentification(),
                                        planningPhase.getReference(),
                                        planningPhase.getTriggerElement(),
                                        planningPhase.getIdeaDate(),
                                        infoCompte,
                                        planningPhase.getStatus(),
                                        planningPhase.getRoleStatus()
                                ))
                        )
                .collect(Collectors.toList());


        return Mono.zip(planningPhaseDto, planificationRecord -> {
            List<PlanningPhaseDto> records = Arrays.stream(planificationRecord)
                    .map(record -> (PlanningPhaseDto) record)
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
    public Mono<PageSupport<PlanningPhaseDto>> getAllPlanificationByRole(RoleStatus role, String user, String idea, String phaseStatus, int page, int size) {
        return buildUriByRole(role, user, idea, phaseStatus, page, size)
                .flatMap(this::retrieveRdvPage)
                .flatMap(this::mapAndFetchCommandements)
                .onErrorResume(e -> {
                    System.err.println("Error during the process: " + e.getMessage());
                    return Mono.empty();
                });
    }

    private Mono<String> buildUriByRole(RoleStatus role, String user, String idea, String phaseStatus, int page, int size) {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/by-user";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                .queryParam("page", page)
                .queryParam("size", size);

        if (idea != null && !idea.isEmpty()) {
            uriBuilder.queryParam("idea", idea);
        }

        if (phaseStatus != null && !phaseStatus.isEmpty()) {
            uriBuilder.queryParam("phaseStatus", phaseStatus);
        }

        if (Agent_Saisie.equals(role)) {
            uriBuilder.queryParam("user", user);
            return Mono.just(uriBuilder.toUriString());
        }

        if (RoleStatus.Suivi.equals(role) || RoleStatus.Top_Manager.equals(role) || RoleStatus.Agent_Meeting.equals(role)) {
            return getByUserId(user)
                    .flatMap(users -> {
                        if (RoleStatus.Suivi.equals(role)) {
                            return this.infoCompteService.getByAdministrationAndProvinceAndRole(
                                            users.getProvince(), users.getAdministration(), Agent_Saisie)
                                    .map(adminUser -> {
                                        List<String> userList = Arrays.asList(adminUser.split(","));
                                        uriBuilder.queryParam("user", (Object[]) userList.toArray(new String[0]));
                                        return uriBuilder.toUriString();
                                    });
                        } else {
                            return this.infoCompteService.getByProvinceAndRole(users.getProvince(), Agent_Saisie)
                                    .map(provinceUser -> {
                                        List<String> userList = Arrays.asList(provinceUser.split(","));
                                        uriBuilder.queryParam("user", (Object[]) userList.toArray(new String[0]));
                                        return uriBuilder.toUriString();
                                    });
                        }
                    })
                    .defaultIfEmpty(uriBuilder.toUriString());
        }

        return Mono.just(uriBuilder.toUriString());
    }
//    @Override
//    public Mono<PageSupport<PlanningPhaseDto>> getAllPlanificationByRole(RoleStatus role, String user, String idea,String phaseStatus, int page, int size) {
//
//        return buildUriByRole(role,user, idea,phaseStatus,  page,  size)
//                .flatMap(this::retrieveRdvPage)
//                .flatMap(this::mapAndFetchCommandements)
//                .onErrorResume(e -> {
//
//                    System.err.println("Error during the process: " + e.getMessage());
//                    return Mono.empty();
//                });
//    }
//    private Mono<String> buildUriByRole(RoleStatus role, String user, String idea, String phaseStatus, int page, int size) {
//        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/by-user";
//        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(baseurl)
//                .queryParam("page", page)
//                .queryParam("size", size);
//
//        if (idea != null && !idea.isEmpty()) {
//            uriBuilder.queryParam("idea", idea);
//        }
//
//        if (Agent_Saisie.equals(role)) {
//            uriBuilder.queryParam("user", user);
//            return Mono.just(uriBuilder.toUriString());
//        }
//
//        if (RoleStatus.Suivi.equals(role) || RoleStatus.Top_Manager.equals(role)  ||RoleStatus.Agent_Meeting.equals(role) ) {
//            return getByUserId(user)
//
//                    .flatMap(users -> {
//                        if (RoleStatus.Suivi.equals(role)) {
//                            return this.infoCompteService.getByAdministrationAndProvinceAndRole(
//                                            users.getProvince(), users.getAdministration(),Agent_Saisie)
//                                    .map(adminUser -> {
//
//                                        List<String> userList = Arrays.asList(adminUser.split(","));
//
//                                        uriBuilder.queryParam("user", userList.toArray(new String[0]));
//                                        return uriBuilder.toUriString();
//                                    });
//                        } else if (RoleStatus.Top_Manager.equals(role)) {
//                            return this.infoCompteService.getByProvinceAndRole(users.getProvince(), Agent_Saisie)
//
//                                    .map(provinceUser -> {
//
//                                        List<String> userList = Arrays.asList(provinceUser.split(","));
//
//                                        uriBuilder.queryParam("user", userList.toArray(new String[0]));
//                                        return uriBuilder.toUriString();
//                                    });
//                        }
//                        else{
//                            return this.infoCompteService.getByProvinceAndRole(users.getProvince(), Agent_Saisie)
//
//                                    .map(provinceUser -> {
//
//                                        List<String> userList = Arrays.asList(provinceUser.split(","));
//
//                                        uriBuilder.queryParam("user", userList.toArray(new String[0]));
//                                        return uriBuilder.toUriString();
//                                    });
//                        }
//                    })
//                    .defaultIfEmpty(uriBuilder.toUriString());
//        }
//
//        return Mono.just(uriBuilder.toUriString());
//    }


    @Override
    public Flux<Reference> getReference() {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/references";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Reference.class);
    }


    @Override
    public Mono<Reference> ReferenceSave(Reference reference) {
        return webClient.post()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/references")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(reference))
                .exchangeToMono(response -> {
                    if (response.headers().contentType().isPresent() &&
                            response.headers().contentType().get().isCompatibleWith(MediaType.APPLICATION_JSON)) {
                        return response.bodyToMono(Reference.class);
                    } else if (response.statusCode().is2xxSuccessful()) {
                        return response.bodyToMono(String.class).flatMap(body -> {
                            if ("success".equals(body)) {
                                return Mono.just(new Reference());
                            }
                            return Mono.error(new UnsupportedMediaTypeException("Unexpected response type: " + body));
                        });
                    } else {
                        return response.bodyToMono(String.class)
                                .flatMap(errorMessage -> Mono.error(new UnsupportedMediaTypeException("Unexpected response type: " + errorMessage)));
                    }
                });
    }

    @Override
    public Mono<PageSupport<PlanningPhaseDto>> searchByType(String type, String idType, int page, int size, String typePM, String year) {


        if ("Programme".equalsIgnoreCase(type)) {
            return getComponentIdsByProgramId(idType)
                    .flatMap(componentResponses -> {
                        List<String> componentIds = componentResponses.stream()
                                .map(ComponentResponse::getComponentId)
                                .collect(Collectors.toList());

                        if (componentIds.isEmpty()) {
                            return Mono.empty();
                        }

                        return getPlanningIdsByComponentIds(componentIds);
                    })
                    .flatMap(planningPhases -> {
                        List<String> planningIds = planningPhases.stream()
                                .map(planningPhaseResp -> planningPhaseResp.getPlanningPhase().getId())
                                .collect(Collectors.toList());

                        if (planningIds.isEmpty()) {
                            return Mono.empty();
                        }
                        return getPlanningsByIds(planningIds, page, size);
                    })
                    .onErrorResume(e -> {
                        System.err.println("Error during the process: " + e.getMessage());
                        return Mono.empty();
                    });
        }
        else if ("Maitre d'Ouvrage".equalsIgnoreCase(type)) {
            return getComponentIdsByProjectManagerId(idType, typePM)
                    .flatMap(componentResponses -> {
                        List<String> componentIds = componentResponses.stream()
                                .map(ComponentResponse::getComponentId)
                                .collect(Collectors.toList());

                        if (componentIds.isEmpty()) {
                            return Mono.empty();
                        }

                        return getPlanningIdsByComponentIds(componentIds);
                    })
                    .flatMap(planningPhases -> {
                        List<String> planningIds = planningPhases.stream()
                                .map(planningPhaseResp -> planningPhaseResp.getPlanningPhase().getId())
                                .collect(Collectors.toList());

                        if (planningIds.isEmpty()) {
                            return Mono.empty();
                        }
                        return getPlanningsByIds(planningIds, page, size);
                    })
                    .onErrorResume(e -> {
                        System.err.println("Error during the process: " + e.getMessage());
                        return Mono.empty();
                    });
        }
        else if ("Partenaire".equalsIgnoreCase(type)) {
            return getComponentIdsByPartenaireId(idType)
                    .flatMap(componentResponses -> {
                        List<String> componentIds = componentResponses.stream()
                                .map(ComponentResponse::getComponentId)
                                .collect(Collectors.toList());

                        if (componentIds.isEmpty()) {
                            return Mono.empty();
                        }

                        return getPlanningIdsByComponentIds(componentIds);
                    })
                    .flatMap(planningPhases -> {
                        List<String> planningIds = planningPhases.stream()
                                .map(planningPhaseResp -> planningPhaseResp.getPlanningPhase().getId())
                                .collect(Collectors.toList());

                        if (planningIds.isEmpty()) {
                            return Mono.empty();
                        }
                        return getPlanningsByIds(planningIds, page, size);
                    })
                    .onErrorResume(e -> {
                        System.err.println("Error during the process: " + e.getMessage());
                        return Mono.empty();
                    });
        }
     else if ("Région".equalsIgnoreCase(type)) {
            return getPlanningIdsByCommune(idType)
                    .flatMap(planningPhases -> {
                        List<String> planningIds = planningPhases.stream()
                                .map(planningPhaseResp -> planningPhaseResp.getPlanningPhase().getId())
                                .collect(Collectors.toList());

                        if (planningIds.isEmpty()) {
                            return Mono.empty();
                        }
                        return getPlanningsByIds(planningIds, page, size);
                    })
                    .onErrorResume(e -> {
                        System.err.println("Error during the process: " + e.getMessage());
                        return Mono.empty();
                    });
        }
     else if ("Secteur".equalsIgnoreCase(type)) {
            return getPlanningIdsBySectorId(idType)
                    .flatMap(planningPhases -> {
                        List<String> planningIds = planningPhases.stream()
                                .map(planningPhaseResp -> planningPhaseResp.getPlanningPhase().getId())
                                .collect(Collectors.toList());

                        if (planningIds.isEmpty()) {
                            return Mono.empty();
                        }
                        return getPlanningsByIds(planningIds, page, size);
                    })
                    .onErrorResume(e -> {
                        System.err.println("Error during the process: " + e.getMessage());
                        return Mono.empty();
                    });
        } else if ("annee".equalsIgnoreCase(type)){

                        return getPlanningsByYear(page,size, year)
                    .onErrorResume(e -> {
                        System.err.println("Error during the process: " + e.getMessage());
                        return Mono.empty();
                    });

        }

        return Mono.error(new IllegalArgumentException("Type non supporté: " + type));
    }

    private Mono<List<ComponentResponse>> getComponentIdsByProgramId(String programId) {
        System.out.println(programId);
        return webClient.get()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/programming-phases/find-by-program-id/{id}", programId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<ComponentResponse>>() {})
                .doOnNext(components -> {
                    if (components == null || components.isEmpty()) {
                        throw new IllegalStateException("Aucun componentId trouvé pour le programme : " + programId);
                    }
                });
    }

    private Mono<List<ComponentResponse>> getComponentIdsByProjectManagerId(String projectManagerId, String typePM) {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/programming-phases/find-by-project-manager-id/"+projectManagerId;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                .queryParam("type", typePM);
        String uri = uriBuilder.buildAndExpand(projectManagerId).toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<ComponentResponse>>() {})
                .onErrorResume(e -> {
                    System.err.println("Error fetching components: " + e.getMessage());
                    return Mono.empty();
                });
    }

    private Mono<List<ComponentResponse>> getComponentIdsByPartenaireId(String partenaireId) {
        return webClient.get()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/programming-phases/find-by-partner-id/{id}", partenaireId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<ComponentResponse>>() {})
                .doOnNext(components -> {
                    if (components == null || components.isEmpty()) {
                        throw new IllegalStateException("Aucun componentId trouvé pour le programme : " + partenaireId);
                    }
                });
    }

    public Mono<List<PlanningPhaseResp>> getPlanningIdsByComponentIds(List<String> componentIds) {
    String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri()
            + "/components/find-planning-ids-by-component-ids";

    UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl);
    componentIds.forEach(id -> uriBuilder.queryParam("ids", id));
    return webClient.get()
            .uri(uriBuilder.toUriString())
            .retrieve()
            .bodyToMono(new ParameterizedTypeReference<List<PlanningPhaseResp>>() {})
            .onErrorResume(e -> {
                System.err.println("Error fetching planning phases: " + e.getMessage());
                return Mono.empty();
            });
    }
    public Mono<List<PlanningPhaseResp>> getPlanningIdsByCommune(String commune) {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components/find-planning-ids-by-commune";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                .queryParam("commune", commune);
        String uri = uriBuilder.buildAndExpand(commune).toUriString();


        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<PlanningPhaseResp>>() {})
                .onErrorResume(e -> {
                    System.err.println("Error fetching planning phases: " + e.getMessage());
                    return Mono.empty();
                });
    }
    public Mono<List<PlanningPhaseResp>> getPlanningIdsBySectorId(String sectorId) {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components/by-id-sector";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                .queryParam("id", sectorId);
        String uri = uriBuilder.buildAndExpand(sectorId).toUriString();


        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<PlanningPhaseResp>>() {})
                .onErrorResume(e -> {
                    System.err.println("Error fetching planning phases: " + e.getMessage());
                    return Mono.empty();
                });
    }

    private Mono<PageSupport<PlanningPhaseDto>> getPlanningsByIds(List<String> planningIds, int page, int size) {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/by-ids";

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                .queryParam("page", page)
                .queryParam("size", size);

        planningIds.forEach(id -> uriBuilder.queryParam("ids", id));
        String uri = uriBuilder.toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<PlanningPhase>>() {})
                .flatMap(pageSupport ->
                        Flux.fromIterable(pageSupport.getContent())
                                .flatMap(planningPhase ->
                                        getByUserId(planningPhase.getCreatedByUserId())
                                                .switchIfEmpty(Mono.error(new IllegalStateException("No User found for ID: " + planningPhase.getCreatedByUserId())))
                                                .map(infoCompte -> new PlanningPhaseDto(
                                                        planningPhase.getId(),
                                                        planningPhase.getIdea(),
                                                        planningPhase.getObjective(),
                                                        planningPhase.getPhaseStatus(),
                                                        planningPhase.getConstraintIdentification(),
                                                        planningPhase.getReference(),
                                                        planningPhase.getTriggerElement(),
                                                        planningPhase.getIdeaDate(),
                                                        infoCompte,
                                                        planningPhase.getStatus(),
                                                        planningPhase.getRoleStatus()
                                                ))
                                )
                                .collectList()
                                .map(updatedList -> new PageSupport<>(updatedList, pageSupport.getNumber(), pageSupport.getSize(), pageSupport.getTotalElements()))
                );
    }


    private Mono<PageSupport<PlanningPhaseDto>> getPlanningsByYear( int page, int size, String year) {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/find-by-year";

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                .queryParam("page", page)
                .queryParam("size", size).queryParam("year", year);

        String uri = uriBuilder.toUriString();
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<PlanningPhase>>() {})
                .flatMap(pageSupport ->
                        Flux.fromIterable(pageSupport.getContent())
                                .flatMap(planningPhase ->
                                        getByUserId(planningPhase.getCreatedByUserId())
                                                .switchIfEmpty(Mono.error(new IllegalStateException("No User found for ID: " + planningPhase.getCreatedByUserId())))
                                                .map(infoCompte -> new PlanningPhaseDto(
                                                        planningPhase.getId(),
                                                        planningPhase.getIdea(),
                                                        planningPhase.getObjective(),
                                                        planningPhase.getPhaseStatus(),
                                                        planningPhase.getConstraintIdentification(),
                                                        planningPhase.getReference(),
                                                        planningPhase.getTriggerElement(),
                                                        planningPhase.getIdeaDate(),
                                                        infoCompte,
                                                        planningPhase.getStatus(),
                                                        planningPhase.getRoleStatus()
                                                ))
                                )
                                .collectList()
                                .map(updatedList -> new PageSupport<>(updatedList, pageSupport.getNumber(), pageSupport.getSize(), pageSupport.getTotalElements()))
                );
    }

    @Override
    public Mono<PlanningPhase> updatePlanning(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/update/" + id;
        return webClient.put()
                .uri(uri)
                .retrieve()
                .bodyToMono(PlanningPhase.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

}