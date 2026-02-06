package ma.provinceberkane.cp_myProject.LaunchPhase;

import ma.provinceberkane.cp_myProject._dto.filePayload.LaunchFile;
import ma.provinceberkane.cp_myProject._dto.launchPhase.Launching;
import ma.provinceberkane.cp_myProject._dto.launchPhase.LaunchingDto;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.ResponseLot;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.PriceSchedule;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface LaunchPhaseService {
    Mono<Launching> saveLaunching(LaunchingDto launching);

    Mono<LaunchingDto> getByComponentId(String id);

    Mono<Lot> lotSave(Lot lot);

    Mono<PriceSchedule> priceScheduleSave(PriceSchedule priceSchedule);

    Flux<PriceSchedule> getAllPriceSchedule(String idLot);

    Flux<Lot> getLotByLaunchingId(String id);

    Flux<Lot> getLotByIdCompenent(String componentId);

    Flux<LaunchFile> getFileLaunching(String id);

    Mono<Void> deletePriceById(String id);

    Mono<Void> deletelotById(String id);

    Mono<Void> deletePriceAndLotById(String lotId);

    Mono<PageSupport<ResponseLot>> getAllByName(String name, int page, int size);

    Mono<PageSupport<Lot>> retrieveRdvPage(String uri);

    Flux<Lot> getLotsByOsStatus(String status);

    Flux<LotDelayStatusDTO> getDelayStatus();
}
