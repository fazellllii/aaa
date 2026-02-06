package ma.provinceberkane.cp_myProject.enterprise;

import ma.provinceberkane.cp_myProject._dto.enterprise.*;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.RequestStatus;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.TypeDispatch;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface EnterpriseService {
    Mono<DispatchDto> DispatchSave(DispatchDto dispatch);

    Flux<Dispatch> getDispatch();

//    Mono<PageSupport<Dispatch>> getDispatchPaging(String userId,TypeDispatch typeDispatch,int page, int size);


    Mono<PageSupport<DispatchWithEnterprise>> getDispatchPaging(String lotId, TypeDispatch typeDispatch, int page, int size);
//    Mono<PageSupport<DispatchWithEnterprise>> getDispatchPaging(String userId, String lotId, TypeDispatch typeDispatch, int page, int size);

    Mono<InfoTypeDispatch> saveInfoDispatch(InfoTypeDispatch infoTypeDispatch);

    Flux<InfoTypeDispatch> getCompanyInstruction();

//    Flux<RequestInfoDto> getAllRequestInfo();

    Mono<RequestInfo> RequestInfoSave(RequestInfo requestInfo);

    Flux<RequestInfo> getRequestInfoByRequestType(String requestType);

    Mono<PageSupport<RequestInfoWithDate>> getRequestInfoByRequestTypePaging(String requestType, String userId, String lotId, int page, int size);

    Flux<WorkPlan> getWorkPlan();

    Mono<WorkPlan> WorkPlanSave(WorkPlan workPlan);


    Flux<InfoTypeDispatch> getInfoTypeDispatchByTypeDispatch(String typeDispatch);

    Flux<WorkPlan> getWorkPlanByLotId(String lotId);

    Flux<WorkPlan> getWorkPlanBetweenDates(String lotId ,String startDate, String endDate);

    Mono<Void> updateEtatPj(String idRequestinfo, Pjetat pjetat);
    Mono<Void> updateStatusInfos(String idRequestinfo, StatusInfo statusInfo);


    Flux<Lot> getLotByEnterpriseId(String enterpriseId);

    Mono<Void> deleteRequestInfoById(String id);

    Mono<PageSupport<Lot>> getAllLotByUserId(String user, int page, int size);
   // Mono<InfoEntrepriseCompte> getInfoEntrepriseCompte(String idUser);

    Mono<Void> updateStatusInfosAndEtatPj(String idRequestinfo, StatusInfoAndEtatPj statusInfoAndEtatPj);

    Mono<Lot> getLotById(String id);
    Mono<Integer> getSumDispatchByTypeDispatch(TypeDispatch typeDispatch, String lotId);


    Mono<PageSupport<RequestInfoDto>> getRequestInfoByRequestStatusPaging(RequestStatus requestStatuses, int page, int size);

//    Mono<PageSupport<RequestInfoWithEntreprise>> getAllRequestInfoByRequestTypePaging(int page, int size);
Mono<PageSupport<RequestInfoDto>> getAllRequestInfoByRequestTypePaging(int page, int size);
    Mono<Void> updateDispatchEtat(String idDispatch, Etat etat);

    Mono<Void> updateEtatPjForDispatch(String idDispatch, Pjetat pjetat);

    Mono<Dispatch> getDispatchByPj(String name);


//    Mono<PageSupport<DispatchWithLot>> getDispatchByNumMarcheOrEtatDispatchOrLotId(String numMarche, TypeDispatch typeDispatch, String lotId, int page, int size);

    Mono<PageSupport<DispatchWithLot>> getDispatchByNumMarcheOrTypeDispatchOrEnterpriseName(String numMarche, TypeDispatch typeDispatch, String enterpriseName, int page, int size);
}
