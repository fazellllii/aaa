package ma.provinceberkane.cp_myProject.LaunchPhase;

import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Component;
import ma.provinceberkane.cp_myProject._dto.filePayload.LaunchFile;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import ma.provinceberkane.cp_myProject._dto.launchPhase.Launching;
import ma.provinceberkane.cp_myProject._dto.launchPhase.LaunchingDto;
import ma.provinceberkane.cp_myProject._dto.launchPhase.enumeration.TypeMarche;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.ResponseLot;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhase;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.PhaseEnum;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.PriceSchedule;
import ma.provinceberkane.cp_myProject._exception.ApiException;
import ma.provinceberkane.cp_myProject._exception.ItemNotFoundException;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.web.reactive.function.BodyInserters.fromValue;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class LaunchPhaseServiceImpl implements LaunchPhaseService {

    private final ServicesInstance servicesInstance;

    WebClient webClient = WebClient.create();

    @Override
    public Mono<Launching> saveLaunching(LaunchingDto launching) {
        return webClient.post()
                .uri(servicesInstance.getLaunchingServiceInstanceUri() + "/launching")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(launching))
                .retrieve()
                .bodyToMono(Launching.class)
                .flatMap(savedLaunching -> {
                    if (savedLaunching.getTypeMarche().equals(TypeMarche.UNIQUE)) {
                        return getComponent(savedLaunching.getComponentId())
                                .flatMap(component -> {
                                    // Only set titled from component name if lot's titled is empty
                                    launching.getLots().forEach(lot -> {
                                        if (lot.getTitled() == null || lot.getTitled().isBlank()) {
                                            lot.setTitled(component.getName());
                                        }
                                    });

                                    return processLotsAndPriceSchedules(savedLaunching, launching.getLots());
                                });
                    } else {

                        return processLotsAndPriceSchedules(savedLaunching, launching.getLots());
                    }
                });
    }

    private Mono<Launching> processLotsAndPriceSchedules(Launching savedLaunching, List<Lot> lots) {
        String launchingId = savedLaunching.getId();

        lots.forEach(lot -> lot.setLaunchingId(launchingId));

        return Flux.fromIterable(lots)
                .flatMap(this::saveLotWithPriceSchedules)
                .then(Mono.just(savedLaunching));
    }

    public Mono<Component> getComponent(String idC) {
        String baseUrl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components/by-id/" + idC;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        String uri = uriBuilder.toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Component.class);
    }

    private Mono<Lot> saveLotWithPriceSchedules(Lot lot) {
        return lotSave(lot)
                .flatMap(savedLot -> {
                    List<PriceSchedule> priceSchedules = lot.getPriceScheduleList();
                    if (priceSchedules != null) {
                        priceSchedules.forEach(priceSchedule -> {
                            priceSchedule.setLotId(savedLot.getId());
                            priceSchedule.setPhaseEnum(PhaseEnum.LAUNCH);
                        });

                        return Flux.fromIterable(priceSchedules)
                                .flatMap(this::priceScheduleSave)
                                .collectList()
                                .then(Mono.just(savedLot));
                    }
                    return Mono.just(savedLot);
                });

    }

    @Override
    public Mono<Lot> lotSave(Lot lot) {
        return webClient.post()
                .uri(servicesInstance.getLaunchingServiceInstanceUri() + "/lots")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(lot))
                .retrieve()
                .bodyToMono(Lot.class);

    }

    @Override
    public Mono<PriceSchedule> priceScheduleSave(PriceSchedule priceSchedule) {

        return webClient.post()
                .uri(servicesInstance.getStudyServiceInstanceUri() + "/prices-schedule")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(priceSchedule))
                .retrieve()
                .bodyToMono(PriceSchedule.class);
    }

    @Override
    public Mono<LaunchingDto> getByComponentId(String id) {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/launching/by-component-id/" + id;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        String uri = uriBuilder.toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Launching.class)
                .flatMap(launching -> getLotByLaunchingId(launching.getId())

                        .flatMap(lot -> getAllPriceSchedule(lot.getId())
                                .collectList()
                                .doOnNext(lot::setPriceScheduleList)
                                .thenReturn(lot))
                        .collectList()
                        .map(lots -> {
                            LaunchingDto dto = new LaunchingDto();
                            dto.setId(launching.getId());
                            dto.setComponentId(launching.getComponentId());
                            dto.setTypeMarche(launching.getTypeMarche());
                            dto.setProcurementMode(launching.getProcurementMode());
                            dto.setInfoPublications(launching.getInfoPublications());
                            dto.setDatePublicationPMMP(launching.getDatePublicationPMMP());
                            dto.setLots(lots);
                            dto.setCreatedAt(launching.getCreatedAt());
                            dto.setUpdatedAt(launching.getUpdatedAt());
                            return dto;
                        }));
    }

    @Override
    public Flux<Lot> getLotByLaunchingId(String LaunchingId) {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/find-by-launching/" + LaunchingId;
        String uri = UriComponentsBuilder.fromUriString(baseUrl).toUriString();
        return WebClient.builder().baseUrl(uri).build().get().retrieve().bodyToFlux(Lot.class);
    }

    @Override
    public Flux<PriceSchedule> getAllPriceSchedule(String idLot) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/prices-schedule/" + idLot;
        String uri = UriComponentsBuilder.fromUriString(baseUrl).toUriString();
        return WebClient.builder().baseUrl(uri).build().get().retrieve().bodyToFlux(PriceSchedule.class);
    }

    @Override
    public Flux<Lot> getLotByIdCompenent(String componentId) {

        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/launching/by-component-id/"
                + componentId;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        String uri = uriBuilder.toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Launching.class)
                .flatMapMany(launching -> getLotByLaunchingId(launching.getId()));

    }

    @Override
    public Flux<LaunchFile> getFileLaunching(String id) {
        return this.getLotByIdCompenent(id)
                .map(lot -> {
                    // Log the lot object for debugging
                    return new LaunchFile(
                            lot.getTitled(),
                            lot.getOpinion(),
                            lot.getOpeningReport(),
                            lot.getCps(),
                            lot.getTreasurerRejections(),
                            lot.getDetailedPriceSchedule(),
                            lot.getArchitectEstimate(),
                            lot.getOthers());
                });
    }

    @Override
    public Mono<Void> deletePriceById(String id) {
        return webClient.delete()
                .uri(servicesInstance.getStudyServiceInstanceUri() + "/prices-schedule/delete-price/" + id)
                .exchangeToMono(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return Mono.empty(); // Indicate successful deletion
                    } else if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new ApiException("Sortie not found with ID: " + id));
                    } else {
                        return response.bodyToMono(String.class)
                                .flatMap(errorMessage -> Mono
                                        .error(new ApiException("Error during deletion: " + errorMessage)));
                    }
                }).onErrorResume(e -> {
                    // Log or handle the error here
                    System.err.println("Error occurred: " + e.getMessage());
                    return Mono.error(new ApiException("Failed to delete lot: " + e.getMessage()));
                }).then();
    }

    @Override
    public Mono<Void> deletelotById(String id) {
        return webClient.delete()
                .uri(servicesInstance.getLaunchingServiceInstanceUri() + "/lots/" + id)
                .exchangeToMono(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return Mono.empty(); // Indicate successful deletion
                    } else if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new ApiException("lot not found with ID: " + id));
                    } else {
                        return response.bodyToMono(String.class)
                                .flatMap(errorMessage -> Mono
                                        .error(new ApiException("Error during deletion: " + errorMessage)));
                    }
                }).onErrorResume(e -> {
                    // Log or handle the error here
                    System.err.println("Error occurred: " + e.getMessage());
                    return Mono.error(new ApiException("Failed to delete lot: " + e.getMessage()));
                }).then();
    }

    @Override
    public Mono<Void> deletePriceAndLotById(String lotId) {
        return deletePriceById(lotId)
                .then(deletelotById(lotId))
                .doOnSuccess(unused -> System.out.println("Les données (prix et lot) ont été supprimées avec succès."))
                .onErrorResume(e -> Mono.error(new ApiException("Échec de la suppression : " + e.getMessage())));
    }

    @Override
    public Mono<PageSupport<ResponseLot>> getAllByName(String name, int page, int size) {
        return buildUri(page, size, name)
                .flatMap(this::retrieveRdvPage)
                .flatMap(this::mapAndFetchCommandements)
                .onErrorResume(e -> {

                    System.err.println("Error during the process: " + e.getMessage());
                    return Mono.empty();
                });
    }

    private Mono<String> buildUri(int page, int size, String name) {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/find-by-title";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("page", page)
                .queryParam("size", size);

        if (name != null && !name.isBlank()) {
            uriBuilder.queryParam("title", name);
        }

        return Mono.just(uriBuilder.toUriString());
    }

    @Override
    public Mono<PageSupport<Lot>> retrieveRdvPage(String uri) {
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<Lot>>() {
                })
                .doOnError(e -> System.err.println("Error fetching the page: " + e.getMessage()));
    }

    public Mono<Launching> getLaunchingById(String idLaunching) {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/launching/" + idLaunching;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        String uri = uriBuilder.toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Launching.class);
    }

    public Mono<Component> getComponentById(String id) {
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
                                return Mono.error(new RuntimeException(
                                        "Internal Server Error while fetching component with ID " + id));
                            }
                            return Mono.error(new RuntimeException("Unexpected error: " + clientResponse.statusCode()));
                        })
                .bodyToMono(Component.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    public Mono<InfoCompte> getByUserId(String userId) {
        String uri = servicesInstance.getCommonServiceInstanceUri() + "/info-compte/" + userId;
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

    private Mono<PageSupport<ResponseLot>> mapAndFetchCommandements(PageSupport<Lot> pageSupport) {
        List<Mono<ResponseLot>> lotDtos = pageSupport.getContent().stream()
                .map(lot -> getLaunchingById(lot.getLaunchingId())
                        .flatMap(launching -> getComponentById(launching.getComponentId())
                                .flatMap(component -> getPlanningPhaseById(component.getPlanningPhase().getId())
                                        .flatMap(planification -> getByUserId(planification.getCreatedByUserId())
                                                .map(infoCompte -> new ResponseLot(
                                                        component.getId(),
                                                        component.getName(),
                                                        infoCompte,
                                                        component.getCommunes(),
                                                        component.getDocumentName(),
                                                        component.getPlanningPhase().getId(),
                                                        lot.getId(),
                                                        lot.getNumberLot(),
                                                        lot.getTitled(),
                                                        lot.getDateVisaTreasurer(),
                                                        lot.getNumbMarch())))))
                        .onErrorResume(e -> Mono.empty()))
                .collect(Collectors.toList());

        return Flux.merge(lotDtos)
                .collectList()
                .map(responseLots -> new PageSupport<>(
                        responseLots,
                        pageSupport.getNumber(),
                        pageSupport.getSize(),
                        pageSupport.getTotalElements()));
    }

    @Override
    public Flux<Lot> getLotsByOsStatus(String status) {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/by-os-status/" + status;
        String uri = UriComponentsBuilder.fromUriString(baseUrl).toUriString();
        return WebClient.builder().baseUrl(uri).build().get().retrieve().bodyToFlux(Lot.class);
    }

    @Override
    public Flux<LotDelayStatusDTO> getDelayStatus() {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/delay-status";
        String uri = UriComponentsBuilder.fromUriString(baseUrl).toUriString();
        return WebClient.builder().baseUrl(uri).build().get().retrieve().bodyToFlux(LotDelayStatusDTO.class);
    }
}
