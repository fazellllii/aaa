package ma.provinceberkane.cp_myProject.FollowingUpPhase;

import java.util.List;

import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.filePayload.FollowingUpFile;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.FollowingUp;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.EtatSortie;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.VisitType;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.FollowingUpObject;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.LotDto;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Motif;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Observation;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.PhaseResponse;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Recommendation;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Sortie;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieDto;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieResponse;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieWithPriceSchedule;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieWithQuantityConsumed;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieWithTechnicianAndLot;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.StatusOrderService;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Person;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FollowingUpPhaseService {
    Flux<FollowingUp> getAll();
    Mono<FollowingUp> getById(String id);
    Flux<FollowingUp> getByComponentId(String id);
    Mono<Void> save(FollowingUp followingUp);
    Mono<Void> saveSortie(Sortie sortie);
    Flux<FollowingUpObject> getFollowingUpObjectwithRole(String userId, String lotId);


    Flux<Recommendation> getRecommendation();
    Mono<Void> deleteSortieById(String id);
    Flux<SortieWithTechnicianAndLot> getAllSortiesWithDetails();
    Flux<SortieDto> getSortieByTechnicianId(String userId);
    Flux<LotDto> getLotByTechnicianId(String technicianId);
    Flux<LotDto> getLotByUserId(String userId);
//    Flux<LotDto> getLotByTechnicianId();
    Flux<Lot> getLotById(String idLot);
    Mono<FollowingUp> getByLotId(String id);
    Flux<Motif> getMotifs();
    Mono<Motif> save(Motif motif);
    Mono<SortieWithPriceSchedule> getLastSortieByLotIdV2(String id);
    Flux<SortieDto> getSortieByLotIdV3(String LotId);
    Mono<FollowingUpFile> getFileFollowingUp(String id);

    Flux<StatusOrderService> getStatusOrderService();

    Mono<StatusOrderService> saveStatusOrderService(StatusOrderService statusOrderService);

    Mono<Person> getPersonByIdUser(String userId);

    Mono<List<SortieResponse>> getFileSortie(String idLot);

    Mono<String> getLastPhaseByComponentId(String idComponent);
    Flux<SortieDto> getSortieTrueByTechnicianId(String userId);

    Mono<PageSupport<SortieDto>> getAllSortieByLot(String lotId, List<VisitType> visitType, int page, int size);


    Mono<PageSupport<SortieWithTechnicianAndLot>> getAllSortieByLotandTechnicienId(String technicianId, int page, int size);

    Mono<String> getLastPhaseBylotId(String lotId);

    Mono<PhaseResponse> getLastPhaseBylotIdV2(String lotId);

    Mono<String> sendNotification(String notificationId,String planningDate);
    Mono<InfoCompte> getInfoCompte(String idUser);
    Flux<Recommendation> getRecommendationWithUserRole(String userId, String lotId);

    Flux<Observation> getObservation();

    Flux<Observation> getObservationwithRole(String userId, String lotId);

    Flux<FollowingUpObject> getFollowingUpObject();


    Mono<PageSupport<LotDto>> getLotsByUserId(String idUser, String type,int page,int size);

    Mono<Void> sendSortieToService(Sortie sortie);


    Mono<Void> updatesortie(String idSortie, EtatSortie validatedByArchitect, EtatSortie validatedByBet);

    Mono<SortieWithQuantityConsumed> getValidatedBetOrArchitect(String lotId, String architectedOrBet);
    Mono<Enterprise> getEntrepriseById(String id);

    // ADD THIS NEW METHOD:
    Flux<SortieDto> getSortieFalseByTechnicianId(String userId);

    Mono<Long> countValidatedSortiesByLotId(String lotId);

}
