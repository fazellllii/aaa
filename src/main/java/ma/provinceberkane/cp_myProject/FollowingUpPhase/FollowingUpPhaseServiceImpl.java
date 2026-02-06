package ma.provinceberkane.cp_myProject.FollowingUpPhase;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import static org.springframework.web.reactive.function.BodyInserters.fromValue;
import org.springframework.web.reactive.function.UnsupportedMediaTypeException;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.Intervenant;
import ma.provinceberkane.cp_myProject._dto.filePayload.FollowingUpFile;
import ma.provinceberkane.cp_myProject._dto.filePayload.support.EngagementFile;
import ma.provinceberkane.cp_myProject._dto.filePayload.support.FollowingUpDetailFile;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.FollowingUp;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.EtatSortie;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.VisitType;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Content;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.FollowingUpObject;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.LotDto;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Motif;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.NotificationRequest;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Observation;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.PhaseResponse;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.PriceSchedulePhaseS;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.QuantityConsumed;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.QuantityConsumedWithPriceSchedule;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Recommendation;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Sortie;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieDto;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieResponse;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieWithPriceSchedule;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieWithQuantityConsumed;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieWithTechnicianAndLot;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.StatusOrderService;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import ma.provinceberkane.cp_myProject._dto.launchPhase.Launching;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._dto.programingPhase.ProgrammingPhase;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Person;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.PersonDto;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.PriceSchedule;
import ma.provinceberkane.cp_myProject._exception.ApiException;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono; // Add this import

@Service
@Slf4j // Add this annotation
@RequiredArgsConstructor
@SuppressWarnings("null")
public class FollowingUpPhaseServiceImpl implements FollowingUpPhaseService {
    private final ServicesInstance servicesInstance;

    @Value("${CONST.ONE_SIGNAL_URL}")
    private String ONE_SIGNAL_URL;

    @Value("${CONST.API_KEY}")
    private String API_KEY;

    WebClient webClient = WebClient.create();

    // Helper method to prevent crashes when a Lot is missing
    private LotDto createFallbackLot(String id) {
        LotDto dto = new LotDto();
        dto.setId(id);
        dto.setTitled("Lot Introuvable (Données manquantes)");
        dto.setNumberLot("N/A");
        dto.setNumbMarch("N/A");
        return dto;
    }

    @Override
    public Flux<SortieDto> getSortieFalseByTechnicianId(String userId) {
        String baseUrlProg = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons/by-user-id/" + userId;
        
        return webClient.get()
                .uri(baseUrlProg)
                .retrieve()
                .onStatus(status -> status.value() == 404, response -> Mono.empty())
                .bodyToMono(Person.class)
                .flatMapMany(person -> {
                    if (person == null || person.getId() == null) {
                        return Flux.empty();
                    }

                    // Call the Core Backend (Service A)
                    // This endpoint now includes the "History Injection" logic we added in Part 1
                    String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                            + "/sortie/find-by-technician-false/" + person.getId();

                    return webClient.get()
                            .uri(baseUrl)
                            .retrieve()
                            .bodyToFlux(Sortie.class)
                            .flatMap(sortie -> {
                                // --- ROBUST LOGIC START ---
                                Mono<LotDto> lotMono;

                                if (sortie.getLotId() != null) {
                                    // Try to get the Lot, but switch to Fallback if empty or error
                                    lotMono = getLotDtoById(sortie.getLotId())
                                            .switchIfEmpty(Mono.just(createFallbackLot(sortie.getLotId())))
                                            .onErrorResume(e -> {
                                                log.error("Error fetching Lot " + sortie.getLotId(), e);
                                                return Mono.just(createFallbackLot(sortie.getLotId()));
                                            });
                                } else {
                                    lotMono = Mono.just(createFallbackLot("Unknown"));
                                }
                                // --- ROBUST LOGIC END ---

                                return lotMono.flatMap(lot ->
                                        getPriceScheduleByIdLot(lot.getId())
                                                .collectList()
                                                .map(priceSchedule -> {
                                                    SortieDto dto = new SortieDto();
                                                    
                                                    dto.setId(sortie.getId());
                                                    dto.setLotDto(lot);
                                                    dto.setTechnicianId(sortie.getTechnicianId());
                                                    dto.setPlanningDate(sortie.getPlanningDate());
                                                    dto.setReelDate(sortie.getReelDate());
                                                    dto.setSiteState(sortie.getSiteState());
                                                    
                                                    // IMPORTANT: Pass the progress rate (calculated by Service A)
                                                    dto.setProgressRate(sortie.getProgressRate());
                                                    
                                                    dto.setPriceSchedulePhaseS(priceSchedule);
                                                    return dto;
                                                })
                                );
                            })
                            .onErrorResume(error -> {
                                log.error("Error processing sorties for user " + userId, error);
                                return Flux.empty();
                            });
                })
                .onErrorResume(error -> {
                    log.error("Error finding person for user " + userId, error);
                    return Flux.empty();
                });
    }

    @Override
    public Flux<FollowingUp> getAll() {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/following-up";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        String uri = uriBuilder.toUriString();
        return webClient.get().uri(uri).retrieve().bodyToFlux(FollowingUp.class);// Log the error
    }

    @Override
    public Mono<FollowingUp> getById(String id) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/following-up/" + id;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        String uri = uriBuilder.toUriString();
        return webClient.get().uri(uri).retrieve().bodyToMono(FollowingUp.class);// Log the error
    }

    @Override
    public Flux<FollowingUp> getByComponentId(String id) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/following-up/by-component-id/" + id;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        String uri = uriBuilder.toUriString();
        return webClient.get().uri(uri).retrieve().bodyToFlux(FollowingUp.class);// Log the error
    }
    @Override
    public Mono<FollowingUp> getByLotId(String id) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/following-up/findFollowingUpByLotId/" + id;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        String uri = uriBuilder.toUriString();
        return webClient.get().uri(uri).retrieve().bodyToMono(FollowingUp.class);// Log the error
    }

    @Override
    public Mono<Void> save(FollowingUp followingUp) {
        return webClient.post()
                .uri(servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/following-up")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(followingUp))
                .exchangeToMono(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return Mono.empty();  // Indicate success without returning data
                    } else {
                        return response.bodyToMono(String.class)
                                .flatMap(errorMessage -> Mono.error(new ApiException("Error response ")));
                    }
                }).onErrorResume(e -> {
                    // Handle or log the error here
                    System.err.println("Error occurred: " + e.getMessage());
                    return Mono.error(new ApiException("Error response"));  // Or handle by propagating the error
                }).then();
    }


    @Override
    public Flux<Recommendation> getRecommendation() {
        String baseurl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/recommendation";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Recommendation.class);
    }
    @Override
    /*public Mono<Void> saveSortie(Sortie sortie) {


            return webClient.post()
                    .uri(servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(fromValue(sortie))
                    .exchangeToMono(response -> {
                        if (response.statusCode().is2xxSuccessful()) {
                            return Mono.empty();  // Indicate success without returning data
                        } else {
                            return response.bodyToMono(String.class)
                                    .flatMap(errorMessage -> Mono.error(new ApiException("Error response ")));
                        }
                    }).onErrorResume(e -> {
                        // Handle or log the error here
                        System.err.println("Error occurred: " + e.getMessage());
                        return Mono.error(new ApiException("Error response"));  // Or handle by propagating the error
                    }).then();


    }
*/
//    public Mono<Void> saveSortie(Sortie sortie) {
//        if (sortie.getId() != null && sortie.getVisitType().get(0).equals(VisitType.PRISE_DES_ATTACHEMENTS)) {
//            List<QuantityConsumed> priceScheduleList = Optional.ofNullable(sortie.getPriceSchedule()).orElse(Collections.emptyList());
//
//            return Flux.fromIterable(priceScheduleList)
//                    .flatMap(quantityConsumed ->
//                            getPriceScheduleById(quantityConsumed.getPriceScheduleId())
//                                    .flatMap(priceSchedule -> {
//                                        if (priceSchedule == null || priceSchedule.getQuantity() == 0) {
//                                            return Mono.error(new ApiException("Invalid price schedule data"));
//                                        }
//
//                                        return getTotalPriceSumByLotId(priceSchedule.getLotId())
//                                                .map(totalPriceSum -> {
//                                                    double weightingFactor = (priceSchedule.getEstimatePrice() / totalPriceSum) * 100;
//
//                                                    quantityConsumed.setWeighting_factor(weightingFactor);
//                                                    quantityConsumed.setAdvancement_rate(
//                                                            (quantityConsumed.getQuantityConsumed() / priceSchedule.getQuantity()) * 100
//                                                    );
//                                                    double totalAdvancement = (quantityConsumed.getQuantityConsumed() / priceSchedule.getQuantity()) *
//                                                            (priceSchedule.getTotalPrice() / totalPriceSum) * 100;
//                                                    quantityConsumed.setTotal_advancement(totalAdvancement);
//
//                                                    double priceService = quantityConsumed.getQuantityConsumed() * priceSchedule.getUnitPrice();
//                                                    quantityConsumed.setPrice_service(priceService);
//
//                                                    return new AbstractMap.SimpleEntry<>(quantityConsumed, totalPriceSum);
//                                                });
//                                    })
//                    )
//                    .collectList()
//                    .doOnNext(quantityConsumedEntries -> {
//                        List<QuantityConsumed> quantityConsumeds = quantityConsumedEntries.stream()
//                                .map(AbstractMap.SimpleEntry::getKey)
//                                .collect(Collectors.toList());
//                        double totalPriceSum = quantityConsumedEntries.stream()
//                                .map(AbstractMap.SimpleEntry::getValue)
//                                .findFirst()
//                                .orElse(1.0); // éviter division par zéro
//                        sortie.setPriceSchedule(quantityConsumeds);
//
//                        double totalAdvancementSum = quantityConsumeds.stream()
//                                .mapToDouble(QuantityConsumed::getTotal_advancement)
//                                .sum();
//                        sortie.setPhysicalAdvancementRate(totalAdvancementSum);
//
//                        double totalPriceServiceSum = quantityConsumeds.stream()
//                                .mapToDouble(QuantityConsumed::getPrice_service)
//                                .sum();
//
//                        double consumedBudgetBRate = (totalPriceServiceSum / totalPriceSum)*100;
//                        sortie.setConsumedBudgetBRate(consumedBudgetBRate);
//
//                    })
//                    .then(sendSortieToService(sortie));
//        }else if(sortie.getId() != null && sortie.getVisitType().get(0).equals(VisitType.ORDINAIRE) )
//        {
//            return sendSortieToService(sortie).then();
//        }
//        else {
//            return sendSortieToService(sortie)
//                    .then(getPersonById(sortie.getTechnicianId()))
//                    .flatMap(person -> getPersonByIdUser(person.getUserId()))
//                    .flatMap(technicien -> sendNotification(technicien.getNotificationId(),sortie.getPlanningDate()))
//                    .then();
//        }
//    }
//

//    public Mono<Void> saveSortie(Sortie sortie) {
//
//        if (sortie.getId() != null && sortie.getVisitType().get(0).equals(VisitType.PRISE_DES_ATTACHEMENTS)) {
//            List<QuantityConsumed> quantityList = Optional.ofNullable(sortie.getPriceSchedule())
//                    .orElse(Collections.emptyList());
//
//            return Flux.fromIterable(quantityList)
//                    .flatMap(quantityConsumed ->
//                            getPriceScheduleById(quantityConsumed.getPriceScheduleId())
//                                    .flatMap(priceSchedule -> {
//                                        if (priceSchedule == null || priceSchedule.getQuantity() == 0) {
//                                            return Mono.error(new ApiException("Invalid price schedule data"));
//                                        }
//
//                                        Mono<Double> totalPriceMono = getTotalPriceSumByLotId(priceSchedule.getLotId());
//                                        Mono<Double> estimatePriceMono = getestimatePriceSumByLotId(priceSchedule.getLotId());
//
//                                        return Mono.zip(totalPriceMono, estimatePriceMono)
//                                                .map(tuple -> {
//                                                    double totalPriceSum = tuple.getT1();
//                                                    double estimatePriceSum = tuple.getT2();
//
//                                                    double weightingFactor = (priceSchedule.getEstimatePrice() / estimatePriceSum) * 100;
//                                                    quantityConsumed.setWeighting_factor(weightingFactor);
//
//                                                    double advancementRate = (quantityConsumed.getQuantityConsumed() / priceSchedule.getQuantity()) * 100;
//                                                    quantityConsumed.setAdvancement_rate(advancementRate);
//
//                                                    double totalAdvancement = (quantityConsumed.getQuantityConsumed() / priceSchedule.getQuantity()) *
//                                                            (priceSchedule.getTotalPrice() / totalPriceSum) * 100;
//                                                    quantityConsumed.setTotal_advancement(totalAdvancement);
//
//                                                    double priceService = quantityConsumed.getQuantityConsumed() * priceSchedule.getUnitPrice();
//                                                    quantityConsumed.setPrice_service(priceService);
//
//                                                    return new AbstractMap.SimpleEntry<>(quantityConsumed, totalPriceSum);
//                                                });
//                                    })
//                    )
//                    .collectList()
//                    .doOnNext(entries -> {
//                        List<QuantityConsumed> updatedList = entries.stream()
//                                .map(AbstractMap.SimpleEntry::getKey)
//                                .collect(Collectors.toList());
//
//                        double totalPriceSum = entries.stream()
//                                .map(AbstractMap.SimpleEntry::getValue)
//                                .findFirst()
//                                .orElse(1.0); // sécurité contre division par zéro
//
//                        sortie.setPriceSchedule(updatedList);
//
//                        double totalAdvancement = updatedList.stream()
//                                .mapToDouble(QuantityConsumed::getTotal_advancement)
//                                .sum();
//                        sortie.setPhysicalAdvancementRate(totalAdvancement);
//
//                        double totalPriceService = updatedList.stream()
//                                .mapToDouble(QuantityConsumed::getPrice_service)
//                                .sum();
//
//                        double consumedBudgetRate = (totalPriceService / totalPriceSum) * 100;
//                        sortie.setConsumedBudgetBRate(consumedBudgetRate);
//                    })
//                    .then(sendSortieToService(sortie));
//
//        } else if (sortie.getId() != null && sortie.getVisitType().get(0).equals(VisitType.ORDINAIRE)) {
//            return sendSortieToService(sortie).then();
//
//        } else {
//            return sendSortieToService(sortie)
//                    .then(getPersonById(sortie.getTechnicianId()))
//                    .flatMap(person -> getPersonByIdUser(person.getUserId()))
//                    .flatMap(technician -> sendNotification(technician.getNotificationId(), sortie.getPlanningDate()))
//                    .then();
//        }
//    }

    public Mono<Void> saveSortie(Sortie sortie) {
        // Safe check for visitType to prevent IndexOutOfBoundsException
        VisitType firstVisitType = (sortie.getVisitType() != null && !sortie.getVisitType().isEmpty())
                ? sortie.getVisitType().get(0)
                : null;

        if (sortie.getId() != null && VisitType.PRISE_DES_ATTACHEMENTS.equals(firstVisitType)) {
            List<QuantityConsumed> quantityList = Optional.ofNullable(sortie.getPriceSchedule())
                    .orElse(Collections.emptyList());

            return Flux.fromIterable(quantityList)
                    .flatMap(quantityConsumed ->
                            getPriceScheduleById(quantityConsumed.getPriceScheduleId())
                                    .flatMap(priceSchedule -> {
                                        if (priceSchedule == null || priceSchedule.getQuantity() == 0) {
                                            return Mono.error(new ApiException("Invalid price schedule data"));
                                        }

                                        Mono<Double> totalPriceMono = getTotalPriceSumByLotId(priceSchedule.getLotId());
                                        Mono<Double> estimatePriceMono = getestimatePriceSumByLotId(priceSchedule.getLotId());

                                        return Mono.zip(totalPriceMono, estimatePriceMono)
                                                    .map(tuple -> {
                                                        @SuppressWarnings("unused")
                                                        double _totalPriceSum = tuple.getT1(); // Reserved for future use
                                                        double estimatePriceSum = tuple.getT2();

                                                        double weightingFactor = (priceSchedule.getEstimatePrice() / estimatePriceSum) * 100;
                                                        quantityConsumed.setWeighting_factor(weightingFactor);

                                                        double advancementRate = (quantityConsumed.getQuantityConsumed() / priceSchedule.getQuantity()) * 100;
                                                        quantityConsumed.setAdvancement_rate(advancementRate);

                                                        double totalAdvancement = (quantityConsumed.getQuantityConsumed() / priceSchedule.getQuantity()) *
                                                                (priceSchedule.getEstimatePrice() / estimatePriceSum) * 100;
                                                        quantityConsumed.setTotal_advancement(totalAdvancement);

                                                        double priceService = quantityConsumed.getQuantityConsumed() * priceSchedule.getUnitPrice();
                                                        quantityConsumed.setPrice_service(priceService);

                                                        // Inject priceSchedule pour usage ultérieur
                                                        quantityConsumed.setPriceSchedule(priceSchedule);

                                                        return quantityConsumed;
                                                });
                                    })
                    )
                    .collectList()
                    .flatMap(updatedList -> {
                        sortie.setPriceSchedule(updatedList);

                        double totalPriceService = updatedList.stream()
                                .mapToDouble(QuantityConsumed::getPrice_service)
                                .sum();

                        double totalAdvancement = updatedList.stream()
                                .mapToDouble(QuantityConsumed::getTotal_advancement)
                                .sum();
                        sortie.setPhysicalAdvancementRate(totalAdvancement);


                        // On récupère un lotId parmi les schedules (en supposant homogénéité)
                        String lotId = updatedList.stream()
                                .map(q -> q.getPriceSchedule().getLotId())
                                .findFirst()
                                .orElse(null);

                        if (lotId == null) {
                            return Mono.error(new ApiException("Missing lotId from price schedules"));
                        }

                        return getTotalPriceSumByLotId(lotId)
                                .flatMap(totalPriceSum -> {
                                    double consumedBudgetRate = (totalPriceService / totalPriceSum) * 100;
                                    sortie.setConsumedBudgetBRate(consumedBudgetRate);
                                    return sendSortieToService(sortie);
                                });
                    });

        } else if (sortie.getId() != null && VisitType.ORDINAIRE.equals(firstVisitType)) {
            return sendSortieToService(sortie).then();

        } else {
            return sendSortieToService(sortie)
                    .then(getPersonById(sortie.getTechnicianId()))
                    .flatMap(person -> getPersonByIdUser(person.getUserId()))
                    .flatMap(technician -> sendNotification(technician.getNotificationId(), sortie.getPlanningDate()))
                    .then();
        }
    }

    public Mono<Double> getTotalPriceSumByLotId(String idLot) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/prices-schedule/" + idLot;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToFlux(PriceSchedule.class)
                .map(PriceSchedule::getTotalPrice) // On extrait totalPrice
                .reduce(0.0, Double::sum);
    }
    public Mono<Double> getestimatePriceSumByLotId(String idLot) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/prices-schedule/" + idLot;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToFlux(PriceSchedule.class)
                .map(PriceSchedule::getEstimatePrice) // On extrait totalPrice
                .reduce(0.0, Double::sum);
    }

@Override
    public Mono<Void> sendSortieToService(Sortie sortie) {

        return webClient.post()
                .uri(servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(sortie))
                .exchangeToMono(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return Mono.empty(); // Indique le succès sans retour de données
                    } else {
                        return response.bodyToMono(String.class)
                                .flatMap(errorMessage -> {
                                    System.err.println("API error: " + errorMessage);
                                    return Mono.error(new ApiException("Error response: " + errorMessage));
                                });
                    }
                })
                .onErrorResume(e -> {
                    System.err.println("Request failed: " + e.getMessage());
                    return Mono.error(new ApiException("Error response"));
                })
                .then();
    }

    @Override
    public Mono<Void> updatesortie(String idSortie, EtatSortie validatedByArchitect, EtatSortie validatedByBet) {
        String baseUrl =servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/"+idSortie ;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        uriBuilder.queryParam("validatedByArchitect", validatedByArchitect);
        uriBuilder.queryParam("validatedByBet", validatedByBet);
        return webClient.put()
                .uri(uriBuilder.toUriString())
                .contentType(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(Void.class);
    }

    @Override
    public Mono<Void> deleteSortieById(String id) {
        return webClient.delete()
                .uri(servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/" + id)
                .exchangeToMono(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return Mono.empty(); // Indicate successful deletion
                    } else if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new ApiException("Sortie not found with ID: " + id));
                    } else {
                        return response.bodyToMono(String.class)
                                .flatMap(errorMessage -> Mono.error(new ApiException("Error during deletion: " + errorMessage)));
                    }
                }).onErrorResume(e -> {
                    // Log or handle the error here
                    System.err.println("Error occurred: " + e.getMessage());
                    return Mono.error(new ApiException("Failed to delete sortie: " + e.getMessage()));
                }).then();
    }

    @Override
    public Flux<SortieWithTechnicianAndLot> getAllSortiesWithDetails() {
        String sortiesUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie";
        String technicianUrlTemplate = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons/by-id/{id}";
        String lotUrlTemplate = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/{id}";

        return webClient.get()
                .uri(sortiesUrl)
                .retrieve()
                .bodyToFlux(Sortie.class)
                .flatMap(sortie -> {
                    // Fetch technician details only if technicianId is not null or empty
                    Mono<Person> technicianMono;
                    if (sortie.getTechnicianId() != null && !sortie.getTechnicianId().trim().isEmpty()) {
                        technicianMono = webClient.get()
                                .uri(technicianUrlTemplate, sortie.getTechnicianId())
                                .retrieve()
                                .bodyToMono(Person.class)
                                .onErrorResume(e -> Mono.just(new Person())); // Return empty Person on error
                    } else {
                        technicianMono = Mono.just(new Person()); // Return empty Person if no technicianId
                    }

                    // Fetch lot details only if lotId is not null or empty
                    Mono<Lot> lotMono;
                    if (sortie.getLotId() != null && !sortie.getLotId().trim().isEmpty()) {
                        lotMono = webClient.get()
                                .uri(lotUrlTemplate, sortie.getLotId())
                                .retrieve()
                                .bodyToMono(Lot.class)
                                .onErrorResume(e -> Mono.just(new Lot())); // Return empty Lot on error
                    } else {
                        lotMono = Mono.just(new Lot()); // Return empty Lot if no lotId
                    }

                    // Combine sortie, technician, and lot into SortieWithTechnicianAndLot
                    return Mono.zip(technicianMono, lotMono)
                            .map(tuple -> {
                                Person technician = tuple.getT1();
                                Lot lot = tuple.getT2();

                                LotDto lotDto = new LotDto();
                                lotDto.setId(lot.getId());
                                lotDto.setNumberLot(lot.getNumberLot());
                                lotDto.setTitled(lot.getTitled());
                                lotDto.setNumbMarch(lot.getNumbMarch());


                                PersonDto personDto = new PersonDto();
                                personDto.setId(technician.getId());
                                personDto.setFirstName(technician.getFirstName());
                                personDto.setLastName(technician.getLastName());

                                SortieWithTechnicianAndLot sortieWithDetails = new SortieWithTechnicianAndLot();
                                sortieWithDetails.setId(sortie.getId());
    //                            sortieWithDetails.setLotId(sortie.getLotId());
                                sortieWithDetails.setLot(lotDto);
//                                sortieWithDetails.setTechnicianId(sortie.getTechnicianId());
                                sortieWithDetails.setTechnician(personDto);
                                sortieWithDetails.setPlanningDate(sortie.getPlanningDate());
                                sortieWithDetails.setValidate(sortie.isValidate());
                                sortieWithDetails.setReelDate(sortie.getReelDate());

                                return sortieWithDetails;
                            });
                });
    }
//

    @Override
    public Flux<SortieDto> getSortieByTechnicianId(String userId) {
        String baseUrlProg = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons/by-user-id/" + userId;
        return webClient.get()
                .uri(baseUrlProg)
                .retrieve()
                .onStatus(status -> status.value() == 404, response -> Mono.empty())
                .bodyToMono(Person.class)
                .flatMapMany(person -> {
                    if (person == null || person.getId() == null) {

                        return Flux.empty();
                    }

                    String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                            + "/sortie/find-by-technician-false/" + person.getId();
                    return webClient.get()
                            .uri(baseUrl)
                            .retrieve()
                            .bodyToFlux(Sortie.class)
                            .flatMap(sortie -> {
                                if (sortie.getLotId() != null) {
                                    return getLotDtoById(sortie.getLotId())
                                            .flatMap(lot -> getPriceScheduleByIdLot(lot.getId())
                                                    .collectList()
                                                    .map(priceSchedule -> {

                                                        SortieDto dto = new SortieDto();

                                                        dto.setId(sortie.getId());
                                                        dto.setLotDto(lot);
                                                        dto.setTechnicianId(sortie.getTechnicianId());
                                                        dto.setPlanningDate(sortie.getPlanningDate());
                                                        dto.setSiteState(sortie.getSiteState());
                                                        dto.setPriceSchedulePhaseS(priceSchedule);
                                                        return dto;
                                                    }));
                                } else {
                                    return Mono.empty();
                                }
                            })
                            .onErrorResume(error -> Flux.empty());
                })
                .onErrorResume(error -> {
                    error.printStackTrace();
                    return Flux.empty();
                });


    }
    @Override
    public Flux<SortieDto> getSortieTrueByTechnicianId(String userId) {

        String baseUrlProg = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons/by-user-id/" + userId;
        return webClient.get()
                .uri(baseUrlProg)
                .retrieve()
                .onStatus(status -> status.value() == 404, response -> Mono.empty())
                .bodyToMono(Person.class)
                .flatMapMany(person -> {
                    if (person == null || person.getId() == null) {
                        return Flux.empty();
                    }

                    String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                            + "/sortie/find-sorties-by-technician/" + person.getId();

                    return webClient.get()
                            .uri(baseUrl)
                            .retrieve()
                            .bodyToFlux(Sortie.class)
                            .flatMap(sortie -> {
                                if (sortie.getLotId() != null) {
                                    return getLotDtoById(sortie.getLotId())
                                            .flatMap(lot -> getPriceScheduleByIdLot(lot.getId())
                                                    .collectList()
                                                    .map(priceSchedule -> {

                                                        SortieDto dto = new SortieDto();

                                                        dto.setId(sortie.getId());
                                                        dto.setLotDto(lot);
                                                        dto.setTechnicianId(sortie.getTechnicianId());
                                                        dto.setPlanningDate(sortie.getPlanningDate());
                                                        dto.setReelDate(sortie.getReelDate());
                                                        dto.setSiteState(sortie.getSiteState());
                                                        dto.setValidate(sortie.isValidate());
                                                        dto.setProgressRate(sortie.getProgressRate());
                                                        dto.setVisitType(sortie.getVisitType());
                                                        dto.setWorkRate(sortie.getWorkRate());
                                                        dto.setAttachedDocument(sortie.getAttachedDocument());
                                                        dto.setPriceSchedulePhaseS(priceSchedule);
                                                        return dto;
                                                    }));
                                } else {
                                    return Mono.empty();
                                }
                            })
                            .onErrorResume(error -> Flux.empty());
                })
                .onErrorResume(error -> {
                    error.printStackTrace();
                    return Flux.empty();
                });


    }

    @Override
    public Mono<PageSupport<SortieDto>> getAllSortieByLot(String lotId,List<VisitType> visitType,int page,int size) {

        return buildUri(lotId,visitType, page, size)
                .flatMap(this::retrieveSortiePage)
                .flatMap(this::mapAndFetchInfo)
                .onErrorResume(e -> {

                    System.err.println("Error during the process: " + e.getMessage());
                    return Mono.empty();
                });
    }



    private Mono<String> buildUri(String lotId,List<VisitType> visitType,int page,int size) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/find-by-lot-id-and-visit-type-validated";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
                                            uriBuilder.queryParam("lotId", lotId);
                                            uriBuilder.queryParam("visitType", visitType);
                                            uriBuilder.queryParam("page", page);
                                            uriBuilder.queryParam("size", size);
                                            return Mono.just(uriBuilder.toUriString());
    }
    private Mono<PageSupport<Sortie>> retrieveSortiePage(String uri) {
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<Sortie>>() {})
                .doOnError(e -> System.err.println("Error fetching the page: " + e.getMessage()));
    }
    Mono<Recommendation> getRecommendation(String id){
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/recommendation/" + id;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(Recommendation.class) ;
    }
    Mono<Observation> getObservation(String id){
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/observation/" + id;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(Observation.class) ;
    }

    private Mono<PageSupport<SortieDto>> mapAndFetchInfo(PageSupport<Sortie> pageSupport) {
        return Flux.fromIterable(pageSupport.getContent())
                .flatMap(sortie -> {
                    Mono<Person> technicianMono = getTechnicianById(sortie.getTechnicianId());
                    Mono<LotDto> lotDtoMono = sortie.getLotId() != null ? getLotDtoById(sortie.getLotId()) : Mono.empty();
                    Mono<List<PriceSchedulePhaseS>> priceScheduleMono = lotDtoMono
                            .flatMap(lot -> getPriceScheduleByIdLott(lot.getId(),sortie.getId()).collectList());

                    Mono<List<Recommendation>> recommendationsMono = Mono.justOrEmpty(sortie.getRecommendations())
                            .defaultIfEmpty(Collections.emptyList())
                            .flatMapMany(Flux::fromIterable)
                            .flatMap(recommendation -> getRecommendation(recommendation.getId()))
                            .collectList()
                            .defaultIfEmpty(Collections.emptyList());


                    Mono<List<Observation>> observationsMono = Mono.justOrEmpty(sortie.getObservations())
                            .defaultIfEmpty(Collections.emptyList())
                            .flatMapMany(Flux::fromIterable)
                            .flatMap(observation -> getObservation(observation.getId()))
                            .collectList()
                            .defaultIfEmpty(Collections.emptyList());

                    return Mono.zip(technicianMono, lotDtoMono, priceScheduleMono, recommendationsMono, observationsMono)
                            .map(tuple -> {
                                Person technician = tuple.getT1();
                                LotDto lot = tuple.getT2();
                                List<PriceSchedulePhaseS> priceSchedule = tuple.getT3();
                                List<Recommendation> recommendations = tuple.getT4();
                                List<Observation> observations = tuple.getT5();

                                SortieDto dto = new SortieDto();
                                dto.setId(sortie.getId());
                                dto.setLotDto(lot);
                                dto.setTechnicianId(sortie.getTechnicianId());
                                dto.setTechnician(technician);
                                dto.setPlanningDate(sortie.getPlanningDate());
                                dto.setReelDate(sortie.getReelDate());
                                dto.setSiteState(sortie.getSiteState());
                                dto.setProgressRate(sortie.getProgressRate());
                                dto.setWorkRate(sortie.getWorkRate());
                                dto.setRecommendations(recommendations);
                                dto.setObservations(observations);
                                dto.setPriceSchedulePhaseS(priceSchedule);
                                dto.setAttachedDocument(sortie.getAttachedDocument());
                                dto.setPhysicalAdvancementRate(sortie.getPhysicalAdvancementRate());
                                dto.setConsumedBudgetBRate(sortie.getConsumedBudgetBRate());
                                return dto;
                            });
                })
                .collectList()
                .map(sortieDtoList -> new PageSupport<>(
                        sortieDtoList,
                        pageSupport.getNumber(),
                        pageSupport.getSize(),
                        pageSupport.getTotalElements()
                ));
    }



    public Mono<LotDto> getLotDtoById(String idLot) {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/" + idLot;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(LotDto.class)
                .onErrorResume(error -> Mono.empty());
    }
    public Flux<PriceSchedulePhaseS> getPriceScheduleByIdLot(String idLot) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/prices-schedule/" + idLot;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToFlux(PriceSchedulePhaseS.class)
                .flatMap(priceSchedulePhaseS ->
                        getLastSortieByLotIdAndVisitType(idLot, Collections.singletonList(VisitType.PRISE_DES_ATTACHEMENTS))
                                .flatMap(lastSortie -> {
                                    if (lastSortie != null && lastSortie.getPriceSchedule() != null && !lastSortie.getPriceSchedule().isEmpty()) {
                                        return Flux.fromIterable(lastSortie.getPriceSchedule())
                                                .filter(lastPriceSchedule ->
                                                        lastPriceSchedule.getPriceScheduleId().equals(priceSchedulePhaseS.getId()))
                                                .next()
                                                .map(lastPriceSchedule -> {
                                                    priceSchedulePhaseS.setQuantityConsumedlast(new QuantityConsumed(
                                                            lastPriceSchedule.getPriceScheduleId(),
                                                            lastPriceSchedule.getQuantityConsumed(),
                                                            lastPriceSchedule.getWeighting_factor(),
                                                            lastPriceSchedule.getAdvancement_rate(),
                                                            lastPriceSchedule.getTotal_advancement(),
                                                            lastPriceSchedule.getPrice_service(),null
                                                    ));
                                                    return priceSchedulePhaseS;
                                                });
                                    }
                                    return Mono.just(priceSchedulePhaseS);
                                })
                                .defaultIfEmpty(priceSchedulePhaseS)
                );
    }
    public Mono<Sortie> getSortieById(String idSortie) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/" +idSortie;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);

        String url = uriBuilder.toUriString();

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(Sortie.class)
                .onErrorResume(error -> Mono.empty());
    }
    public Flux<PriceSchedulePhaseS> getPriceScheduleByIdLott(String idLot ,String idSortie) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/prices-schedule/" + idLot;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToFlux(PriceSchedulePhaseS.class)
                .flatMap(priceSchedulePhaseS ->
                        getSortieById(idSortie)
                                .flatMap(lastSortie -> {
                                    if (lastSortie != null && lastSortie.getPriceSchedule() != null && !lastSortie.getPriceSchedule().isEmpty()) {
                                        return Flux.fromIterable(lastSortie.getPriceSchedule())
                                                .filter(lastPriceSchedule ->
                                                        lastPriceSchedule.getPriceScheduleId().equals(priceSchedulePhaseS.getId()))
                                                .next()
                                                .map(lastPriceSchedule -> {
                                                    priceSchedulePhaseS.setQuantityConsumedlast(new QuantityConsumed(
                                                            lastPriceSchedule.getPriceScheduleId(),
                                                            lastPriceSchedule.getQuantityConsumed(),
                                                            lastPriceSchedule.getWeighting_factor(),
                                                            lastPriceSchedule.getAdvancement_rate(),
                                                            lastPriceSchedule.getTotal_advancement(),
                                                            lastPriceSchedule.getPrice_service(),null
                                                    ));
                                                    return priceSchedulePhaseS;
                                                });
                                    }
                                    return Mono.just(priceSchedulePhaseS);
                                })
                                .defaultIfEmpty(priceSchedulePhaseS)
                );
    }

    public Mono<Sortie> getLastSortieByLotId(String idLot) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/find-last-sortie/" + idLot;

        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(Sortie.class)
                .onErrorResume(error -> Mono.empty());
    }
    public Mono<Sortie> getLastSortieByLotIdAndVisitType(String idlot,List<VisitType> visitTypes) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/find-last-sortie-and-visit-type" ;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        uriBuilder.queryParam("idlot", idlot);
        uriBuilder.queryParam("visitType", visitTypes);
        String url = uriBuilder.toUriString();

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(Sortie.class)
                .onErrorResume(error -> Mono.empty());
    }

@Override
public Flux<LotDto> getLotByUserId(String userId) {

                String baseUrlProg = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons/by-user-id/" + userId;
                return webClient.get()
                        .uri(baseUrlProg)
                        .retrieve()
                        .onStatus(status -> status.value() == 404, response -> Mono.empty())
                        .bodyToMono(Person.class)
            .flatMapMany(person -> {
                if (person == null || person.getId() == null) {
                    return Flux.empty();
                }

                String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                        + "/following-up/find-by-technician/" + person.getId();

                return webClient.get()
                        .uri(baseUrl)
                        .retrieve()
                        .bodyToFlux(FollowingUp.class)
                        .flatMap(followingUp -> {
                            if (followingUp.getLotId() != null) {
                                return getLotById(followingUp.getLotId())
                                        .map(lot -> {
                                            LotDto dto = new LotDto();
                                            dto.setId(lot.getId());
                                            dto.setNumberLot(lot.getNumberLot());
                                            dto.setTitled(lot.getTitled());
                                            dto.setNumbMarch(lot.getNumbMarch());
                                            return dto;
                                        });
                            } else {
                                return Flux.empty();
                            }
                        })
                        .onErrorResume(error -> Flux.empty());
            })
            .onErrorResume(error -> {
                error.printStackTrace();
                return Flux.empty();
            });
}


    @Override
    public Flux<LotDto> getLotByTechnicianId(String technicianId) {
        // Source 1: Get lots from FollowingUp records where technician is in responsibles_status
        String followingUpUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                + "/following-up/find-by-technician/" + technicianId;

        Flux<String> lotIdsFromFollowingUp = webClient.get()
                .uri(followingUpUrl)
                .retrieve()
                .bodyToFlux(FollowingUp.class)
                .filter(followingUp -> followingUp.getLotId() != null && !followingUp.getLotId().isEmpty())
                .map(FollowingUp::getLotId)
                .onErrorResume(e -> {
                    System.out.println("[DEBUG] Error fetching from FollowingUp: " + e.getMessage());
                    return Flux.empty();
                });

        // Source 2: Get ALL sorties and filter by technicianId to get distinct lot IDs
        // This approach doesn't require a new endpoint on the following-up service
        String allSortiesUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie";

        Flux<String> lotIdsFromSorties = webClient.get()
                .uri(allSortiesUrl)
                .retrieve()
                .bodyToFlux(Sortie.class)
                .filter(sortie -> technicianId.equals(sortie.getTechnicianId()))
                .map(Sortie::getLotId)
                .filter(lotId -> lotId != null && !lotId.isEmpty())
                .distinct()
                .onErrorResume(e -> {
                    System.out.println("[DEBUG] Error fetching from Sorties: " + e.getMessage());
                    return Flux.empty();
                });

        // Combine both sources and get unique lot IDs
        return Flux.merge(lotIdsFromFollowingUp, lotIdsFromSorties)
                .distinct()
                .doOnNext(lotId -> System.out.println("[DEBUG] Found lotId: " + lotId))
                .flatMap(lotId -> {
                    return getLotById(lotId)
                            .map(lot -> {
                                LotDto dto = new LotDto();
                                dto.setId(lot.getId());
                                dto.setNumberLot(lot.getNumberLot());
                                dto.setTitled(lot.getTitled());
                                dto.setNumbMarch(lot.getNumbMarch());
                                return dto;
                            })
                            .onErrorResume(e -> {
                                System.out.println("[DEBUG] Error fetching lot: " + e.getMessage());
                                return Flux.empty();
                            });
                })
                .distinct(LotDto::getId)
                .doOnComplete(() -> System.out.println("[DEBUG] getLotByTechnicianId completed"))
                .onErrorResume(error -> {
                    error.printStackTrace();
                    return Flux.empty();
                });
    }



    @Override
    public Flux<Lot> getLotById(String idLot) {

        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/" + idLot;
        String uri = UriComponentsBuilder.fromUriString(baseUrl).toUriString();
        return WebClient.builder().baseUrl(uri).build().get().retrieve().bodyToFlux(Lot.class);
    }

    @Override
    public Flux<Motif> getMotifs() {
        String baseurl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/motif";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Motif.class);
    }

    @Override
    public Mono<Motif> save(Motif motif) {
        return webClient.post()
                .uri(servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/motif")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(motif))
                .retrieve()
                .bodyToMono(Motif.class);
    }


@Override
public Mono<SortieWithPriceSchedule> getLastSortieByLotIdV2(String id) {
    String uri = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/find-last-sortie/" + id;

    return webClient.get()
            .uri(uri)
            .retrieve()
            .bodyToMono(SortieWithPriceSchedule.class)
            .flatMap(sortie -> {
                if (sortie.getPriceSchedule() == null || sortie.getPriceSchedule().isEmpty()) {
                    return Mono.just(sortie);
                }


                return getTechnicianById(sortie.getTechnicianId())
                        .flatMap(technician -> {



                            sortie.setTechnician(technician);

                            return Flux.fromIterable(sortie.getPriceSchedule())
                                    .flatMap(priceSchedule -> getPriceScheduleById(priceSchedule.getPriceScheduleId())
                                            .map(detailedPrice -> new QuantityConsumedWithPriceSchedule(
                                                    detailedPrice.getId(),
                                                    priceSchedule.getQuantityConsumed(),
                                                    detailedPrice.getServiceDescription(),
                                                    detailedPrice.getUnit(),
                                                    detailedPrice.getUnitPrice(),
                                                    detailedPrice.getTotalPrice(),
                                                    detailedPrice.getQuantity()
                                            ))
                                            .defaultIfEmpty(new QuantityConsumedWithPriceSchedule(
                                                    priceSchedule.getPriceScheduleId(),
                                                    priceSchedule.getQuantityConsumed(),
                                                    null, null, null, null, null
                                            )))
                                    .collectList()
                                    .map(enrichedPriceSchedule -> {
                                        sortie.setPriceSchedule(enrichedPriceSchedule);
                                        return sortie;
                                    });
                        })
                        .defaultIfEmpty(sortie);
            })
            .onErrorResume(e -> Mono.empty());
}


    public Mono<Person> getTechnicianById(String technicianId) {
        if (technicianId == null || technicianId.trim().isEmpty()) {
            return Mono.empty();
        }
        String technicianUrlTemplate = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons/by-id/{id}";
        return webClient.get()
                .uri(technicianUrlTemplate, technicianId)
                .retrieve()
                .bodyToMono(Person.class)
                .onErrorResume(e -> Mono.empty());
    }


    public Mono<PriceSchedule> getPriceScheduleById(String priceScheduleId) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/prices-schedule/get-by-id/" + priceScheduleId;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(PriceSchedule.class)
                .onErrorResume(e -> Mono.empty());
    }


    @Override
    public Flux<SortieDto> getSortieByLotIdV3(String LotId) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                + "/sortie/find-last-sortie/" + LotId;

        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToFlux(Sortie.class)
                .flatMap(sortie -> {
                    return getTechnicianById(sortie.getTechnicianId())
                            .flatMap(technician -> {


                    if (sortie.getLotId() != null) {
                        return getLotDtoById(sortie.getLotId())
                                .flatMap(lot -> getPriceScheduleByIdLot(lot.getId())
                                        .collectList()
                                        .map(priceSchedule -> {

                                            SortieDto dto = new SortieDto();

                                            dto.setId(sortie.getId());
                                            dto.setLotDto(lot);
                                            dto.setTechnicianId(sortie.getTechnicianId());
                                            dto.setTechnician(technician);
                                            dto.setPlanningDate(sortie.getPlanningDate());
                                            dto.setReelDate(sortie.getReelDate());
                                            dto.setSiteState(sortie.getSiteState());
                                            dto.setPriceSchedulePhaseS(priceSchedule);
                                            return dto;
                                        }));
                    } else {
                        return Mono.empty();
                    }});
                })
                .onErrorResume(error -> Flux.empty());
    }



    //**************************file********************
    @Override
    public Mono<FollowingUpFile> getFileFollowingUp(String id) {
        String uri = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/following-up/by-component-id/" + id;

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(FollowingUp.class)
                .flatMap(following -> {

                    List<EngagementFile> engagementFiles = following.getEngagement().stream()
                            .map(engagement -> {

                                return new EngagementFile(
                                        engagement.getCommitmentDocument(),
                                        engagement.getAmendmentDocument()

                               );
                            })
                            .toList();
                    List<FollowingUpDetailFile> followingUpDetailFiles = following.getFollowUpDetails().stream()
                            .map(followUpDetail -> {

                                return new FollowingUpDetailFile(
                                        followUpDetail.getDocumentName()

                               );
                            })
                            .toList();

                    FollowingUpFile programmingFile = new FollowingUpFile(
                            engagementFiles,
                            followingUpDetailFiles

                    );


                    return Mono.just(programmingFile);
                });
    }

    @Override
    public Flux<StatusOrderService> getStatusOrderService() {
        String baseurl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/order_service_status";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(StatusOrderService.class);
    }


    @Override
    public Mono<StatusOrderService> saveStatusOrderService(StatusOrderService statusOrderService) {
        return webClient.post()
                .uri(servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/order_service_status")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(statusOrderService))
                .exchangeToMono(response -> {
                    if (response.headers().contentType().isPresent() &&
                            response.headers().contentType().get().isCompatibleWith(MediaType.APPLICATION_JSON)) {
                        return response.bodyToMono(StatusOrderService.class);
                    } else if (response.statusCode().is2xxSuccessful()) {
                        return response.bodyToMono(String.class).flatMap(body -> {
                            if ("success".equals(body)) {
                                return Mono.just(new StatusOrderService());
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
    public Mono<Person> getPersonByIdUser(String userId) {
        String baseUrlProg = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons/by-user-id/" + userId;

        return webClient.get()
                .uri(baseUrlProg)
                .retrieve()
                .onStatus(status -> status.value() == 404, response -> Mono.empty())
                .bodyToMono(Person.class);
    }

    public Mono<Person> getPersonById(String Id) {
        if (Id == null || Id.trim().isEmpty()) {
            return Mono.empty();
        }
        String baseUrlProg = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons/by-id/" + Id;
        return webClient.get()
                .uri(baseUrlProg)
                .retrieve()
                .onStatus(status -> status.value() == 404, response -> Mono.empty())
                .bodyToMono(Person.class)
                .onErrorResume(e -> Mono.empty());
    }

    @Override
    public Mono<List<SortieResponse>> getFileSortie(String idLot) {
        String uri = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/find-by-lot-id/" + idLot;

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(Sortie.class)
                .flatMap(sortie -> {

                    List<String> attachedDocuments = sortie.getAttachedDocument();
                    if (attachedDocuments == null || attachedDocuments.isEmpty()) {
                        return Mono.empty();
                    }
                    return Mono.just(new SortieResponse(idLot, attachedDocuments));
                })
                .collectList()
                .onErrorResume(error -> {

                    return Mono.just(List.of());
                });
    }


    @Override
    public Mono<String> getLastPhaseByComponentId(String idComponent) {
        String programmingPhaseUri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/programming-phases/existe-by-component-id/" + idComponent;
        String studyPhaseUri = servicesInstance.getStudyServiceInstanceUri() + "/existe-by-component-id/" + idComponent;
        String launchPhaseUri = servicesInstance.getLaunchingServiceInstanceUri() + "/launching/if-exist-by-component-id/" + idComponent;
        String followingUpPhaseUri = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/following-up/if-exist-by-component-id/" + idComponent;


        Mono<Boolean> programmingPhaseMono = webClient.get()
                .uri(UriComponentsBuilder.fromUriString(programmingPhaseUri).toUriString())
                .retrieve()
                .bodyToMono(Boolean.class);

        Mono<Boolean> studyPhaseMono = webClient.get()
                .uri(UriComponentsBuilder.fromUriString(studyPhaseUri).toUriString())
                .retrieve()
                .bodyToMono(Boolean.class);

        Mono<Boolean> launchPhaseMono = webClient.get()
                .uri(UriComponentsBuilder.fromUriString(launchPhaseUri).toUriString())
                .retrieve()
                .bodyToMono(Boolean.class);

        Mono<Boolean> followingUpPhaseMono = webClient.get()
                .uri(UriComponentsBuilder.fromUriString(followingUpPhaseUri).toUriString())
                .retrieve()
                .bodyToMono(Boolean.class);


        return Mono.zip(programmingPhaseMono, studyPhaseMono, launchPhaseMono, followingUpPhaseMono)
                .map(tuple -> {
                    Boolean programmingPhase = tuple.getT1();
                    Boolean studyPhase = tuple.getT2();
                    Boolean launchPhase = tuple.getT3();
                    Boolean followingUpPhase = tuple.getT4();


                    if (Boolean.TRUE.equals(followingUpPhase)) {
                        return "Suivi";
                    } else if (Boolean.TRUE.equals(launchPhase)) {
                        return "Lancement";
                    } else if (Boolean.TRUE.equals(studyPhase)) {
                        return "Etude";
                    } else if (Boolean.TRUE.equals(programmingPhase)) {

                        return "Programmation";
                    } else {
                        return "Aucune phase disponible";
                    }
                });
    }

public Mono<PageSupport<Sortie>> fetchSortiePage(String technicianId, int page, int size) {
    String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/find-sorties-by-technician-paging";

    UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
            .queryParam("technicianId", technicianId)
            .queryParam("page", page)
            .queryParam("size", size);

    return webClient.get()
            .uri(uriBuilder.build(true).toUri())
            .retrieve()
            .bodyToMono(new ParameterizedTypeReference<PageSupport<Sortie>>() {})
            .onErrorResume(e -> Mono.empty());
}

    @Override
    public Mono<PageSupport<SortieWithTechnicianAndLot>> getAllSortieByLotandTechnicienId(String technicianId, int page, int size) {
        return fetchSortiePage(technicianId, page, size)
                .flatMap(this::mapAndFetchInfoo)
                .onErrorResume(e -> Mono.just(new PageSupport<>(List.of(), page, size, 0)));
    }

    private Mono<PageSupport<SortieWithTechnicianAndLot>> mapAndFetchInfoo(PageSupport<Sortie> pageSupport) {
        return Flux.fromIterable(pageSupport.getContent())
                .flatMap(sortie -> {
                    Mono<LotDto> lotDtoMono = sortie.getLotId() != null ? getLotDtoById(sortie.getLotId()) : Mono.just(new LotDto());

                    Mono<Person> technicianMono = getTechnicianById(sortie.getTechnicianId());


                    return Mono.zip(lotDtoMono,technicianMono)
                            .map(tuple -> {
                                Person technician = tuple.getT2();
                                LotDto lot = tuple.getT1();

                                // Création des objets DTO
                                LotDto lotDto = new LotDto();
                                lotDto.setId(lot.getId());
                                lotDto.setNumberLot(lot.getNumberLot());
                                lotDto.setTitled(lot.getTitled());
                                lotDto.setNumbMarch(lot.getNumbMarch());

                                PersonDto personDto = new PersonDto();
                                personDto.setId(technician.getId());
                                personDto.setFirstName(technician.getFirstName());
                                personDto.setLastName(technician.getLastName());

                                // Construction de l'objet final
                                SortieWithTechnicianAndLot sortieWithDetails = new SortieWithTechnicianAndLot();
                                sortieWithDetails.setId(sortie.getId());
                                sortieWithDetails.setLot(lotDto);
                                sortieWithDetails.setTechnician(personDto);
                                sortieWithDetails.setPlanningDate(sortie.getPlanningDate());
                                sortieWithDetails.setValidate(sortie.isValidate());
                                sortieWithDetails.setReelDate(sortie.getReelDate());

                                return sortieWithDetails;
                            });
                })
                .collectList()
                .map(sortieList -> new PageSupport<>(
                        sortieList,
                        pageSupport.getNumber(),
                        pageSupport.getSize(),
                        pageSupport.getTotalElements()
                ));
    }
    @Override
    public Mono<String> getLastPhaseBylotId(String lotId) {
        String followingUpPhaseUri = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                + "/following-up/if-exist-by-lot-id/" + lotId;
        return webClient.get()
                .uri(UriComponentsBuilder.fromUriString(followingUpPhaseUri).toUriString())
                .retrieve()
                .bodyToMono(Boolean.class)
                .defaultIfEmpty(false) // Si aucune valeur reçue, considère "false"
                .map(exists -> exists ? "Suivi" : "Lancement");
    }

    @Override
    public Mono<PhaseResponse> getLastPhaseBylotIdV2(String lotId) {
        String followingUpPhaseUri = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                + "/following-up/if-exist-by-lot-id/" + lotId;

        return webClient.get()
                .uri(UriComponentsBuilder.fromUriString(followingUpPhaseUri).toUriString())
                .retrieve()
                .bodyToMono(Boolean.class)
                .defaultIfEmpty(false) // Si aucune valeur reçue, considère "false"
                .map(exists -> new PhaseResponse(exists ? "Suivi" : "Lancement"));
    }


@Override
    public Mono<String> sendNotification( String notificationId,String planningDate) {
        NotificationRequest request = new NotificationRequest(
                "d8cb3bc9-aded-47e4-9166-26966c8c2a1a",
                new String[]{notificationId},
                new Content("Nouvelle sortie!"),
                new Content("Vous avez une nouvelle sortie à cette date : " + planningDate)
        );

        return webClient.post()
                .uri(UriComponentsBuilder.fromUriString(ONE_SIGNAL_URL).toUriString())
                .header("Authorization", "Basic " + API_KEY)
                .header("Content-Type", "application/json")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class);
    }

    public Mono<Lot> getlotById(String id) {

        String baseurl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/"+id;

        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(Lot.class);
    }

@Override
    public Mono<InfoCompte> getInfoCompte(String idUser) {

        String baseurl = servicesInstance.getCommonServiceInstanceUri() + "/info-compte/"+idUser;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(InfoCompte.class);
    }

    public Mono<Launching> getLaunchingById(String id) {



        String baseurl = servicesInstance.getLaunchingServiceInstanceUri() + "/launching/"+id;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(Launching.class);
    }
    public Mono<ProgrammingPhase> getProgrammingPhaseByIdComponent(String id) {


        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/programming-phases/by-component-id/"+id;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(ProgrammingPhase.class);
    }



    @Override
    public Flux<Recommendation> getRecommendationWithUserRole(String userId, String lotId) {
        return getInfoCompte(userId)
                .flatMap(userDetails -> getlotById(lotId)
                        .flatMap(lot -> getLaunchingById(lot.getLaunchingId())
                                .flatMap(launching -> getProgrammingPhaseByIdComponent(launching.getComponentId())
                                        .flatMap(programmingPhase -> {
                                            if (programmingPhase.getSector() == null) {
                                                System.out.println("Ce lot n'a aucun secteur associé.");
                                                return Mono.empty();
                                            }

                                            // Déterminer l'administration
                                            String administration;
                                            switch (userDetails.getAdministration().toLowerCase()) {
                                                case "province":
                                                    administration = Intervenant.TECHNICIEN_SUIVIE.name();
                                                    break;
                                                case "architecte":
                                                    administration = Intervenant.ARCHITECTE.name();
                                                    break;
                                                case "bet":
                                                    administration = Intervenant.BET.name();
                                                    break;
                                                default:
                                                    administration = userDetails.getAdministration();
                                            }

                                            // Construire l'URL et le retourner
                                            String url = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                                                    + "/recommendation/"
                                                    + programmingPhase.getSector().getId() + "/"
                                                    + administration;

                                            return Mono.just(url);
                                        })
                                )
                        )
                )
                .flatMapMany(url -> webClient.get()
                        .uri(url)
                        .retrieve()
                        .bodyToFlux(Recommendation.class)
                        .onErrorResume(e -> {
                            System.err.println("Erreur lors de la récupération des recommandations : " + e.getMessage());
                            return Flux.empty();
                        })
                );
    }
    @Override
    public Flux<FollowingUpObject> getFollowingUpObjectwithRole(String userId, String lotId) {
        return getInfoCompte(userId)
                .flatMap(userDetails -> getlotById(lotId)
                        .flatMap(lot -> getLaunchingById(lot.getLaunchingId())
                                .flatMap(launching -> getProgrammingPhaseByIdComponent(launching.getComponentId())
                                        .flatMap(programmingPhase -> {
                                            if (programmingPhase.getSector() == null) {
                                                System.out.println("Ce lot n'a aucun secteur associé.");
                                                return Mono.empty();
                                            }

                                            // Déterminer l'administration
                                            String administration;
                                            switch (userDetails.getAdministration().toLowerCase()) {
                                                case "province":
                                                    administration = Intervenant.TECHNICIEN_SUIVIE.name();
                                                    break;
                                                case "architecte":
                                                    administration = Intervenant.ARCHITECTE.name();
                                                    break;
                                                case "bet":
                                                    administration = Intervenant.BET.name();
                                                    break;
                                                default:
                                                    administration = userDetails.getAdministration();
                                            }

                                            // Construire l'URL et le retourner
                                            String url = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                                                    + "/objective/"
                                                    + programmingPhase.getSector().getId() + "/"
                                                    + administration;

                                            return Mono.just(url);
                                        })
                                )
                        )
                )
                .flatMapMany(url -> webClient.get()
                        .uri(url)
                        .retrieve()
                        .bodyToFlux(FollowingUpObject.class)
                        .onErrorResume(e -> {
                            System.err.println("Erreur lors de la récupération des FollowingUpObject : " + e.getMessage());
                            return Flux.empty();
                        })
                );
    }






    @Override
    public Flux<Observation> getObservation() {
        String baseurl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/observation";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Observation.class);
    }
    @Override

    public Flux<Observation> getObservationwithRole(String userId, String lotId) {
        return getInfoCompte(userId)
                .flatMap(userDetails -> getlotById(lotId)
                        .flatMap(lot -> getLaunchingById(lot.getLaunchingId())
                                .flatMap(launching -> getProgrammingPhaseByIdComponent(launching.getComponentId())
                                        .flatMap(programmingPhase -> {
                                            if (programmingPhase.getSector() == null) {
                                                System.out.println("Ce lot n'a aucun secteur associé.");
                                                return Mono.empty();
                                            }

                                            // Déterminer l'administration
                                            String administration;
                                            switch (userDetails.getAdministration().toLowerCase()) {
                                                case "province":
                                                    administration = Intervenant.TECHNICIEN_SUIVIE.name();
                                                    break;
                                                case "architecte":
                                                    administration = Intervenant.ARCHITECTE.name();
                                                    break;
                                                case "bet":
                                                    administration = Intervenant.BET.name();
                                                    break;
                                                default:
                                                    administration = userDetails.getAdministration();
                                            }

                                            // Construire l'URL et le retourner
                                            String url = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                                                    + "/observation/"
                                                    + programmingPhase.getSector().getId() + "/"
                                                    + administration;

                                            return Mono.just(url);
                                        })
                                )
                        )
                )
                .flatMapMany(url -> webClient.get()
                        .uri(url)
                        .retrieve()
                        .bodyToFlux(Observation.class)
                        .onErrorResume(e -> {
                            System.err.println("Erreur lors de la récupération des Observation : " + e.getMessage());
                            return Flux.empty();
                        })
                );
    }


    @Override
    public Flux<FollowingUpObject> getFollowingUpObject() {
            String baseurl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/objective";
            return webClient.get()
                    .uri(baseurl)
                    .retrieve()
                    .bodyToFlux(FollowingUpObject.class);

    }
    public Flux<String> getStudyByEntrepriseIdForArchitecte(String entrepriseId) {
        return webClient.get()
                .uri(servicesInstance.getStudyServiceInstanceUri() + "/by-enterprise/" + entrepriseId)
                .retrieve()
                .bodyToFlux(String.class);
    }
    public Flux<String> getStudyByEntrepriseIdForBet(String entrepriseId) {
        return webClient.get()
                .uri(servicesInstance.getStudyServiceInstanceUri() + "/component-bet/" + entrepriseId)
                .retrieve()
                .bodyToFlux(String.class);
    }



    public Flux<String> getLaunchingByComponentIds(List<String> componentIds) {
        String baseurl = servicesInstance.getLaunchingServiceInstanceUri().replaceAll("/$", "");
        // Joindre les IDs avec des virgules et supprimer tous les caractères inutiles (crochets, guillemets, espaces)
        String joinedIds = String.join(",", componentIds)
                .replaceAll("[\"\\[\\]\\s]", ""); // Supprime les guillemets, crochets et espaces inutiles

        // Construire l'URL avec les IDs joints correctement
        String uri = baseurl + "/launching/get-launchings-by-component-ids/" + joinedIds;

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(String.class);
    }

//    public Mono<InfoEntrepriseCompte> getInfoEntrepriseCompte(String idUser) {
//        String baseurl = servicesInstance.getCommonServiceInstanceUri() + "/info-entreprise-compte/"+idUser;
//        return webClient.get()
//                .uri(baseurl)
//                .retrieve()
//                .bodyToMono(InfoEntrepriseCompte.class);
//    }
    @Override
//    public Mono<PageSupport<LotDto>> getLotsByUserId(String idUser, String type,int page ,int size) {
//        if(type=="architecte"){
//            return getInfoEntrepriseCompte(idUser)  // Récupère l'info de l'entreprise
//                    .flatMap(info -> this.getStudyByEntrepriseIdForArchitecte(info.getEnterpriseId())  // Utilise flatMap pour récupérer les IDs d'études
//                            .collectList())  // Collecte les résultats dans une liste
//                    .flatMapMany(studyEntrepriseIds -> this.getLaunchingByComponentIds(studyEntrepriseIds)) // Passe la liste à la méthode getLaunchingByComponentIds
//                    .collectList()  // Collecte les IDs de lancement
//                    .flatMap(launchingIds -> {  // Appelle directement l'API pour récupérer les lots en fonction des IDs des lancements
//
//
//                        String baseurl = servicesInstance.getLaunchingServiceInstanceUri().replaceAll("/$", "");
//                        // Joindre les IDs avec des virgules et supprimer tous les caractères inutiles (crochets, guillemets, espaces)
//                        String joinedIds = String.join(",", launchingIds)
//                                .replaceAll("[\"\\[\\]\\s]", ""); // Supprime les guillemets, crochets et espaces inutiles
//
//                        // Construire l'URL avec les IDs joints correctement
//                        String uri = baseurl + "/lots/page-by-launchungs/" + joinedIds + "?page=" + page + "&size=" + size;
//                        return webClient.get()
//                                .uri(uri)
//                                .retrieve()
//                                .bodyToMono(new ParameterizedTypeReference<PageSupport<LotDto>>() {});
//                    });
//        }
//        else
//            return getInfoEntrepriseCompte(idUser)  // Récupère l'info de l'entreprise
//                    .flatMap(info -> this.getStudyByEntrepriseIdForBet(info.getEnterpriseId())  // Utilise flatMap pour récupérer les IDs d'études
//                            .collectList())  // Collecte les résultats dans une liste
//                    .flatMapMany(studyEntrepriseIds -> this.getLaunchingByComponentIds(studyEntrepriseIds)) // Passe la liste à la méthode getLaunchingByComponentIds
//                    .collectList()  // Collecte les IDs de lancement
//                    .flatMap(launchingIds -> {  // Appelle directement l'API pour récupérer les lots en fonction des IDs des lancements
//
//
//                        String baseurl = servicesInstance.getLaunchingServiceInstanceUri().replaceAll("/$", "");
//                        // Joindre les IDs avec des virgules et supprimer tous les caractères inutiles (crochets, guillemets, espaces)
//                        String joinedIds = String.join(",", launchingIds)
//                                .replaceAll("[\"\\[\\]\\s]", ""); // Supprime les guillemets, crochets et espaces inutiles
//
//                        // Construire l'URL avec les IDs joints correctement
//                        String uri = baseurl + "/lots/page-by-launchungs/" + joinedIds + "?page=" + page + "&size=" + size;
//                        return webClient.get()
//                                .uri(uri)
//                                .retrieve()
//                                .bodyToMono(new ParameterizedTypeReference<PageSupport<LotDto>>() {});
//                    });
//
//    }
    public Mono<PageSupport<LotDto>> getLotsByUserId(String idUser, String type, int page, int size) {
        Mono<List<String>> studyEntrepriseIdsMono = ("architecte".equals(type))
                ? getInfoCompte(idUser).flatMap(info -> getStudyByEntrepriseIdForArchitecte(info.getEnterpriseId()).collectList())
                : getInfoCompte(idUser).flatMap(info -> getStudyByEntrepriseIdForBet(info.getEnterpriseId()).collectList());

        return studyEntrepriseIdsMono
                .flatMapMany(this::getLaunchingByComponentIds)
                .collectList()
                .flatMap(launchingIds -> {
                    String baseurl = servicesInstance.getLaunchingServiceInstanceUri().replaceAll("/$", "");
                    String joinedIds = String.join(",", launchingIds).replaceAll("[\"\\[\\]\\s]", "");
                    String uri = baseurl + "/lots/page-by-launchungs/" + joinedIds + "?page=" + page + "&size=" + size;
                    return webClient.get()
                            .uri(uri)
                            .retrieve()
                            .bodyToMono(new ParameterizedTypeReference<PageSupport<LotDto>>() {});
                });
    }
    public Mono<PriceSchedule> getPriceById(String id) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/prices-schedule/get-by-id/" + id;

        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(PriceSchedule.class)
                .onErrorResume(error -> Mono.empty()); // Gérer les erreurs proprement sans interrompre la chaîne réactive
    }
@Override
    public Mono<SortieWithQuantityConsumed> getValidatedBetOrArchitect(String lotId, String architectedOrBet) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/latestbyLotValidatedBetOrArchitect";

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("lotId", lotId)
                .queryParam("architectedOrBet", architectedOrBet);

        return webClient.get()
                .uri(uriBuilder.toUriString())
                .retrieve()
                .bodyToMono(SortieWithQuantityConsumed.class)
                .flatMap(sortie -> Flux.fromIterable(sortie.getPriceSchedule()) // Transformer la liste en Flux
                        .flatMap(quantityConsumed -> getPriceById(quantityConsumed.getPriceScheduleId()) // Fetch the full PriceSchedule by ID
                                .map(priceSchedule -> {
                                    quantityConsumed.setPriceSchedule(priceSchedule); // Replace the priceScheduleId with the full PriceSchedule object
                                    return quantityConsumed;
                                })
                                .defaultIfEmpty(quantityConsumed) // If no PriceSchedule is found, keep the original QuantityConsumed object
                        )
                        .collectList() // Convert the Flux into a List
                        .map(updatedList -> {
                            sortie.setPriceSchedule(updatedList); // Update the PriceSchedule list in SortieWithQuantityConsumed
                            return sortie;
                        })
                )
                .onErrorResume(error -> Mono.empty()); // Prevent errors from blocking the response
    }
@Override
    public Mono<Enterprise> getEntrepriseById(String id) {
        String baseurl = servicesInstance.getStudyServiceInstanceUri() + "/enterprises/"+id;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(Enterprise.class);
    }

    @Override
    public Mono<Long> countValidatedSortiesByLotId(String lotId) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie/count-validated/" + lotId;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(Long.class)
                .onErrorResume(e -> {
                    log.error("Error counting validated sorties for lot {}: {}", lotId, e.getMessage());
                    return Mono.just(0L);
                });
    }


}

