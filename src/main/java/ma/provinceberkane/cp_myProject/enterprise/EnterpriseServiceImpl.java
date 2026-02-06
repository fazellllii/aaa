package ma.provinceberkane.cp_myProject.enterprise;

import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.enterprise.*;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.EtatDispatch;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.EtatPj;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.RequestStatus;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.TypeDispatch;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.web.reactive.function.BodyInserters.fromValue;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class EnterpriseServiceImpl implements  EnterpriseService{
    private final ServicesInstance servicesInstance;
    WebClient webClient = WebClient.create();
    @Override
    public Mono<DispatchDto> DispatchSave(DispatchDto dispatch) {

        Etat etat = new Etat(EtatDispatch.SEND, LocalDateTime.now());
        dispatch.setEtat(Collections.singletonList(etat));
        Pjetat pjetat=new Pjetat(EtatPj.DEPOSEE, LocalDateTime.now());
        dispatch.setPjetats(Collections.singletonList(pjetat));

        return webClient.post()
                .uri(servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(dispatch))
                .retrieve()
                .bodyToMono(DispatchDto.class);
    }

    @Override
    public Flux<Dispatch> getDispatch() {
        String baseurl = servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Dispatch.class);
    }
    public Mono<InfoTypeDispatch> getInfoTypeDispatchById(String id) {
        String baseurl = servicesInstance.getEnterpriseServiceInstanceUri() + "/info_type_dispatch/"+id;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(InfoTypeDispatch.class);
    }
    public Mono<Lot> getlotById(String id) {
        String baseurl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/"+id;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(Lot.class);
    }

//    @Override
//
//    public Mono<PageSupport<Dispatch>> getDispatchPaging(String userId, TypeDispatch typeDispatch, int page, int size) {
//        // Construction correcte de l'URI
//        UriComponentsBuilder uriBuilder = UriComponentsBuilder
//                .fromUriString(servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch/paging")
//                .queryParam("page", page)
//                .queryParam("size", size);
//
//        if (userId != null) {
//            uriBuilder.queryParam("userId", userId);
//        }
//        if (typeDispatch != null) {
//            uriBuilder.queryParam("typeDispatch", typeDispatch);
//        }
//
//        String uri = uriBuilder.encode().toUriString();
//
//        return webClient.get()
//                .uri(uri)
//                .retrieve()
//                .bodyToMono(new ParameterizedTypeReference<PageSupport<Dispatch>>() {})
//                .flatMap(pageSupport -> Flux.fromIterable(pageSupport.getContent())
//                        .flatMap(dispatch -> getInfoTypeDispatchById(dispatch.getInfoTypeDispatch())
//                                .map(info -> {
//                                    dispatch.setInfoTypeDispatch(info.getLabel()); // Remplace l'ID par le label
//                                    return dispatch;
//                                })
//                                .defaultIfEmpty(dispatch) // Si infoTypeDispatch est null, on garde l'objet tel quel
//                        )
//                        .collectList()
//                        .map(updatedList -> new PageSupport<>(
//                                updatedList,
//                                pageSupport.getNumber(),
//                                pageSupport.getSize(),
//                                pageSupport.getTotalElements()
//                        )))
//                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
//    }

@Override
public Mono<PageSupport<DispatchWithEnterprise>> getDispatchPaging(String lotId, TypeDispatch typeDispatch, int page, int size) {
    // Construction de l'URL
    UriComponentsBuilder uriBuilder = UriComponentsBuilder
            .fromUriString(servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch/paging")
            .queryParam("page", page)
            .queryParam("size", size);

//    if (userId != null) {
//        uriBuilder.queryParam("userId", userId);
//    }
    if (lotId != null) {
        uriBuilder.queryParam("lotId", lotId);
    }
    if (typeDispatch != null) {
        uriBuilder.queryParam("typeDispatch", typeDispatch);
    }

    String uri = uriBuilder.encode().toUriString();

    return webClient.get()
            .uri(uri)
            .retrieve()
            .bodyToMono(new ParameterizedTypeReference<PageSupport<Dispatch>>() {})
            .flatMap(pageSupport ->
                    Flux.fromIterable(pageSupport.getContent())

                            .flatMap(dispatch ->
                                    getInfoTypeDispatchById(dispatch.getInfoTypeDispatch())
                                            .map(infoType -> {
                                                dispatch.setInfoTypeDispatch(infoType.getLabel()); // Remplace l'ID par le libellé
                                                return dispatch;
                                            })
                                            .defaultIfEmpty(dispatch) // Si non trouvé, on garde l'objet tel quel
                            )
                            
                            .flatMap(dispatch ->
                                    getInfoCompte(dispatch.getUserId())
                                            .flatMap(infoCompte ->
                                                    getlotById(dispatch.getLotId())
                                                            .map(lot -> new DispatchWithEnterprise(
                                                                    dispatch.getId(),
                                                                    dispatch.getLotId(),
                                                                    dispatch.getNumMarche(),
                                                                    dispatch.getTypeDispatch(),
                                                                    dispatch.getInfoTypeDispatch(), // Maintenant, c'est le label
                                                                    dispatch.getEtat(),
                                                                    dispatch.getPj(),
                                                                    dispatch.getPjetats(),
                                                                    dispatch.getComment(),
                                                                    dispatch.getUserId(),
                                                                    lot,
                                                                    infoCompte.getAdministration(),
                                                                    dispatch.getCreatedAt()
                                                            ))
                                            )
                                            .defaultIfEmpty(new DispatchWithEnterprise(
                                                    dispatch.getId(),
                                                    dispatch.getLotId(),
                                                    dispatch.getNumMarche(),
                                                    dispatch.getTypeDispatch(),
                                                    dispatch.getInfoTypeDispatch(), // Maintenant, c'est le label
                                                    dispatch.getEtat(),
                                                    dispatch.getPj(),
                                                    dispatch.getPjetats(),
                                                    dispatch.getComment(),
                                                    dispatch.getUserId(),
null,
                                                    null,
                                                    dispatch.getCreatedAt()
                                            ))
                            )
                            .collectList()
                            .map(updatedList -> new PageSupport<>(
                                    updatedList,
                                    pageSupport.getNumber(),
                                    pageSupport.getSize(),
                                    pageSupport.getTotalElements()
                            ))
            )
            .doOnError(e -> System.err.println("Error: " + e.getMessage()));
}



    @Override
    public Mono<InfoTypeDispatch> saveInfoDispatch(InfoTypeDispatch infoTypeDispatch) {
        return webClient.post()
                .uri(servicesInstance.getEnterpriseServiceInstanceUri() + "/info_type_dispatch")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(infoTypeDispatch))
                .retrieve()
                .bodyToMono(InfoTypeDispatch.class);
    }

    @Override
    public Flux<InfoTypeDispatch> getCompanyInstruction() {
        String baseurl = servicesInstance.getEnterpriseServiceInstanceUri() + "/company_instruction";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(InfoTypeDispatch.class);
    }


//    @Override
//    public Flux<RequestInfoDto> getAllRequestInfo() {
//        String requestInfoUrl = servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info";
//        String lotUrlTemplate = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/{id}";
//
//        return webClient.get()
//                .uri(requestInfoUrl)
//                .retrieve()
//                .bodyToFlux(RequestInfo.class)
//                .flatMap(requestInfo -> {
//                    if (requestInfo.getLotId() == null) {
//                        return Mono.just(convertToDto(requestInfo, null));
//                    }
//                    return webClient.get()
//                            .uri(lotUrlTemplate, requestInfo.getLotId())
//                            .retrieve()
//                            .bodyToMono(Lot.class)
//                            .map(this::convertToLotDtoV2) // Convertir Lot en LotDtoV2
//                            .map(lotDtoV2 -> convertToDto(requestInfo, lotDtoV2))
//                            .defaultIfEmpty(convertToDto(requestInfo, null));
//                });
//    }
//
//    private RequestInfoDto convertToDto(RequestInfo requestInfo, LotDtoV2 lot) {
//        return new RequestInfoDto(
//                requestInfo.getId(),
//                requestInfo.getRequestType(),
//                requestInfo.getComment(),
//                requestInfo.getRaisedHand(),
//                requestInfo.getCps(),
//                requestInfo.getDecompte(),
//                lot,
//                requestInfo.getMarcheNumber(),
//                requestInfo.getStatusInfos(),
//                requestInfo.getPj(),
//                requestInfo.getPjetats(),
//                requestInfo.getUserId(),
//                null
//
//        );
//    }
//    private LotDtoV2 convertToLotDtoV2(Lot lot) {
//        return new LotDtoV2(
//                lot.getId(),
//                lot.getTitled(),
//                lot.getEnterprise(),
//                lot.getNumbMarch()
//        );
//    }


    @Override
    public Mono<RequestInfo> RequestInfoSave(RequestInfo requestInfo) {
        StatusInfo statusInfo = new StatusInfo(RequestStatus.SEND, LocalDateTime.now());
        requestInfo.setStatusInfos(Collections.singletonList(statusInfo));

        return webClient.post()
                .uri(servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestInfo)
                .retrieve()
                .bodyToMono(RequestInfo.class);
    }


    @Override
    public Flux<RequestInfo> getRequestInfoByRequestType(String requestType) {
        String uri = servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info/find-by-request-type/" + requestType;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(RequestInfo.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
}

    @Override
    public Mono<PageSupport<RequestInfoWithDate>> getRequestInfoByRequestTypePaging(String requestType, String userId, String lotId, int page, int size) {
        String uri = UriComponentsBuilder.fromUriString(servicesInstance.getEnterpriseServiceInstanceUri() +
                        "/request_info/find-by-request-type-paging/{requestType}/{userId}/{lotId}") // Ajout des {} pour les paramètres
                .queryParam("page", page)
                .queryParam("size", size)
                .encode()
                .toUriString();

        return webClient.get()
                .uri(uri, requestType, userId,lotId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<RequestInfoWithDate>>() {})
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Flux<WorkPlan> getWorkPlan() {
        String baseurl = servicesInstance.getEnterpriseServiceInstanceUri() + "/work_plan";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(WorkPlan.class);
    }

    @Override
    public Mono<WorkPlan> WorkPlanSave(WorkPlan workPlan) {
        return webClient.post()
                .uri(servicesInstance.getEnterpriseServiceInstanceUri() + "/work_plan")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(workPlan))
                .retrieve()
                .bodyToMono(WorkPlan.class);
    }


    public Mono<RequestInfo> getRequestInfoById(String requestInfoId) {
        return webClient.get()
                .uri(servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info/" + requestInfoId)
                .retrieve()
                .bodyToMono(RequestInfo.class);
    }

    public Mono<RequestInfo> updateRequestInfo(String requestInfoId, RequestInfo updatedRequestInfo) {
        return webClient.put()
                .uri(servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info/" + requestInfoId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(updatedRequestInfo))
                .retrieve()
                .bodyToMono(RequestInfo.class);
    }


    @Override
    public Flux<InfoTypeDispatch> getInfoTypeDispatchByTypeDispatch(String typeDispatch) {
        String uri = servicesInstance.getEnterpriseServiceInstanceUri() + "/info_type_dispatch/type_dispatch/" + typeDispatch;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(InfoTypeDispatch.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));

    }


    @Override
    public Flux<WorkPlan> getWorkPlanByLotId(String lotId) {
        String uri = servicesInstance.getEnterpriseServiceInstanceUri() + "/work_plan/byLot/" + lotId;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(WorkPlan.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Flux<WorkPlan> getWorkPlanBetweenDates(String lotId ,String startDate, String endDate) {
        String baseUrl =servicesInstance.getEnterpriseServiceInstanceUri() + "/work_plan/between-dates/" + lotId ;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("startDate", startDate)
                .queryParam("endDate", endDate);

        return webClient.get()
                .uri(uriBuilder.toUriString())
                .retrieve()
                .bodyToFlux(WorkPlan.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));

    }

    @Override
    public Mono<Void> updateEtatPj(String idRequestinfo,Pjetat pjetat) {
        String baseUrl =servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info/"+idRequestinfo+"/etatPj" ;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        pjetat.setDate(LocalDateTime.now());

        return webClient.put()
                .uri(uriBuilder.toUriString())
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(pjetat))
                .retrieve()
                .bodyToMono(Void.class);
    }

    @Override
    public Mono<Void> updateStatusInfos(String idRequestinfo, StatusInfo statusInfo) {
        String baseUrl =servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info/"+idRequestinfo+"/statusInfos" ;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        statusInfo.setDate(LocalDateTime.now());
        return webClient.put()
                .uri(uriBuilder.toUriString())
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(statusInfo))
                .retrieve()
                .bodyToMono(Void.class);
    }
    @Override
    public Mono<Void> updateStatusInfosAndEtatPj(String idRequestinfo, StatusInfoAndEtatPj statusInfoAndEtatPj) {
        String baseUrl = servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info/" + idRequestinfo + "/status-infos-and-etat-pj";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        // Mettre à jour la date uniquement si l'objet existe
        if (statusInfoAndEtatPj.getStatusInfos() != null) {
            statusInfoAndEtatPj.getStatusInfos().setDate(LocalDateTime.now());
        }
        if (statusInfoAndEtatPj.getPjetats() != null) {
            statusInfoAndEtatPj.getPjetats().setDate(LocalDateTime.now());
        }



        return webClient.put()
                .uri(uriBuilder.toUriString())
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(statusInfoAndEtatPj)) // Jackson va exclure les champs null
                .retrieve()
                .bodyToMono(Void.class);
    }

//    @Override
//    public Mono<InfoEntrepriseCompte> getInfoEntrepriseCompte(String idUser) {
//        String baseurl = servicesInstance.getCommonServiceInstanceUri() + "/info-entreprise-compte/"+idUser;
//        return webClient.get()
//                .uri(baseurl)
//                .retrieve()
//                .bodyToMono(InfoEntrepriseCompte.class);
//    }
public Mono<InfoCompte> getInfoCompte(String idUser) {
        String baseurl = servicesInstance.getCommonServiceInstanceUri() + "/info-compte/"+idUser;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(InfoCompte.class);
    }
    @Override
    public Mono<PageSupport<Lot>> getAllLotByUserId(String user, int page, int size) {
        return this.getInfoCompte(user)
                .flatMap(infoEntrepriseCompte -> {
                    String baseurl = servicesInstance.getLaunchingServiceInstanceUri()
                            + "/lots/by-enterprise-pageable/" + infoEntrepriseCompte.getEnterpriseId();
                    UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseurl)
                            .queryParam("page", page)
                            .queryParam("size", size);
                    System.out.println(baseurl);
                    return webClient.get()
                            .uri(uriBuilder.toUriString())
                            .retrieve()
                            .bodyToMono(new ParameterizedTypeReference<PageSupport<Lot>>() {})
                            .doOnError(e -> System.err.println("Error fetching the page: " + e.getMessage()));
                });
    }


    @Override
    public Flux<Lot> getLotByEnterpriseId(String enterpriseId) {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/by-enterprise";

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("enterpriseId", enterpriseId);

        String uri = uriBuilder.toUriString();
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(Lot.class);
    }

    @Override
    public Mono<Void> deleteRequestInfoById(String id) {
        return webClient.delete()
                .uri(servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info/"+id)
                .retrieve()
                .bodyToMono(Void.class);
    }

    @Override
    public Mono<Lot> getLotById(String id) {
        String uri = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/{id}";

        return webClient.get()
                .uri(uri, id)
                .retrieve()
                .bodyToMono(Lot.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
}

    @Override
    public Mono<Integer> getSumDispatchByTypeDispatch(TypeDispatch typeDispatch, String lotId) {
        String baseUrl = servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch/count";

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("typeDispatch", typeDispatch) .queryParam("lotId", lotId);
        String uri = uriBuilder.toUriString();
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Integer.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }
    @Override
    public Mono<PageSupport<RequestInfoDto>> getRequestInfoByRequestStatusPaging(RequestStatus requestStatus, int page, int size) {
        String uri = UriComponentsBuilder.fromUriString(servicesInstance.getEnterpriseServiceInstanceUri() +
                        "/request_info/request-info")
                .queryParam("page", page)
                .queryParam("size", size)
                .queryParam("status", requestStatus)
                .encode()
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<RequestInfoWithDate>>() {})
                .flatMap(pageSupport -> Flux.fromIterable(pageSupport.getContent())
                        .filter(requestInfo -> {
                            List<StatusInfo> statusInfos = requestInfo.getStatusInfos();
                            if (statusInfos != null && !statusInfos.isEmpty()) {
                                StatusInfo lastStatus = statusInfos.get(statusInfos.size() - 1);
                                return lastStatus.getRequestStatus() == requestStatus;
                            }
                            return false;
                        })
                        .map(requestInfo -> {
                            // Garde seulement le dernier état
                            requestInfo.setStatusInfos(Collections.singletonList(
                                    requestInfo.getStatusInfos().get(requestInfo.getStatusInfos().size() - 1)
                            ));
                            return requestInfo;
                        })
                        .flatMap(requestInfo ->
                                this.getLotById(requestInfo.getLotId()) // Récupérer le lot
                                        .flatMap(lot -> this.getEnterpriseById(lot.getEnterprise().getId()) // Récupérer l'entreprise du lot
                                                .map(enterprise -> {
                                                    // Construire LotDtoV2
                                                    LotDtoV2 lotDto = new LotDtoV2();
                                                    lotDto.setId(lot.getId());
                                                    lotDto.setTitled(lot.getTitled());
                                                    lotDto.setEnterprise(enterprise);
                                                    lotDto.setNumbMarch(lot.getNumbMarch());

                                                    // Construire RequestInfoDto
                                                    return new RequestInfoDto(
                                                            requestInfo.getId(),
                                                            requestInfo.getRequestType(),
                                                            requestInfo.getComment(),
                                                            requestInfo.getRaisedHand(),
                                                            requestInfo.getCps(),
                                                            requestInfo.getDecompte(),
                                                            requestInfo.getAvenant(),
                                                            lotDto,
                                                            requestInfo.getMarcheNumber(),
                                                            requestInfo.getStatusInfos(),
                                                            requestInfo.getPj(),
                                                            requestInfo.getPjetats(),
                                                            requestInfo.getUserId(),
                                                            requestInfo.getCreatedAt()
                                                    );
                                                })
                                        )
                        )
                        .collectList()
                        .map(filteredList -> new PageSupport<>(
                                filteredList,
                                page,
                                size,
                                filteredList.size() // Mise à jour du totalElements
                        )))
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }


    public Mono<Enterprise> getEnterpriseById(String id) {
        String baseurl = servicesInstance.getStudyServiceInstanceUri() + "/enterprises/"+id;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(Enterprise.class);
    }

//    @Override
//    public Mono<PageSupport<RequestInfoWithEntreprise>> getAllRequestInfoByRequestTypePaging(int page, int size) {
//        String uri = UriComponentsBuilder.fromUriString(servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info")
//                .queryParam("page", page)
//                .queryParam("size", size)
//                .encode()
//                .toUriString();
//
//        return webClient.get()
//                .uri(uri)
//                .retrieve()
//                .bodyToMono(new ParameterizedTypeReference<PageSupport<RequestInfoWithDate>>() {})
//                .flatMap(pageSupport ->
//                        Flux.fromIterable(pageSupport.getContent())
//                                .map(requestInfo -> {
//                                    // Garder uniquement le dernier status s'il existe
//                                    List<StatusInfo> statusInfos = requestInfo.getStatusInfos();
//                                    if (statusInfos != null && !statusInfos.isEmpty()) {
//                                        requestInfo.setStatusInfos(Collections.singletonList(statusInfos.get(statusInfos.size() - 1)));
//                                    }
//                                    return requestInfo;
//                                })
//                                .flatMap(requestInfo ->
//                                        this.getInfoEntrepriseCompte(requestInfo.getUserId()) // Récupération de InfoEntrepriseCompte
//                                                .flatMap(infoEntrepriseCompte ->
//                                                        this.getEnterpriseById(infoEntrepriseCompte.getEnterpriseId()) // Récupération de l'Enterprise
//                                                                .map(enterprise -> new RequestInfoWithEntreprise(
//                                                                        requestInfo.getId(),
//                                                                        requestInfo.getRequestType(),
//                                                                        requestInfo.getStatementNumber(),
//                                                                        requestInfo.getComment(),
//                                                                        requestInfo.getRaisedHand(),
//                                                                        requestInfo.getCps(),
//                                                                        requestInfo.getAvenant(),
//                                                                        requestInfo.getDecompte(),
//                                                                        requestInfo.getLotId(),
//                                                                        requestInfo.getMarcheNumber(),
//                                                                        requestInfo.getStatusInfos(),
//                                                                        requestInfo.getMotif(),
//                                                                        requestInfo.getDateAcuseReception(),
//                                                                        requestInfo.getPj(),
//                                                                        requestInfo.getPjetats(),
//                                                                        enterprise,
//                                                                        requestInfo.getCreatedAt()
//                                                                ))
//                                                )
//                                )
//                                .collectList()
//                                .map(updatedList -> new PageSupport<>(
//                                        updatedList,
//                                        pageSupport.getNumber(),
//                                        pageSupport.getSize(),
//                                        pageSupport.getTotalElements()
//                                ))
//                )
//                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
//    }
    @Override
    public Mono<PageSupport<RequestInfoDto>> getAllRequestInfoByRequestTypePaging(int page, int size) {
        String uri = UriComponentsBuilder.fromUriString(servicesInstance.getEnterpriseServiceInstanceUri() + "/request_info")
                .queryParam("page", page)
                .queryParam("size", size)
                .encode()
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<RequestInfoWithDate>>() {})
                .flatMap(pageSupport ->
                        Flux.fromIterable(pageSupport.getContent())
                                .map(requestInfo -> {
                                    // Garder uniquement le dernier statut s'il existe
                                    List<StatusInfo> statusInfos = requestInfo.getStatusInfos();
                                    if (statusInfos != null && !statusInfos.isEmpty()) {
                                        requestInfo.setStatusInfos(Collections.singletonList(statusInfos.get(statusInfos.size() - 1)));
                                    }
                                    return requestInfo;
                                })
                                .flatMap(requestInfo ->
                                        this.getLotById(requestInfo.getLotId()) // Récupérer le lot
                                                .flatMap(lot -> this.getEnterpriseById(lot.getEnterprise().getId()) // Récupérer l'entreprise du lot
                                                        .map(enterprise -> {
                                                            // Construire LotDtoV2
                                                            LotDtoV2 lotDto = new LotDtoV2();
                                                            lotDto.setId(lot.getId());
                                                            lotDto.setTitled(lot.getTitled());
                                                            lotDto.setEnterprise(enterprise);
                                                            lotDto.setNumbMarch(lot.getNumbMarch());

                                                            // Construire RequestInfoDto
                                                            return new RequestInfoDto(
                                                                    requestInfo.getId(),
                                                                    requestInfo.getRequestType(),
                                                                    requestInfo.getComment(),
                                                                    requestInfo.getRaisedHand(),
                                                                    requestInfo.getCps(),
                                                                    requestInfo.getDecompte(),
                                                                    requestInfo.getAvenant(),
                                                                    lotDto,
                                                                    requestInfo.getMarcheNumber(),
                                                                    requestInfo.getStatusInfos(),
                                                                    requestInfo.getPj(),
                                                                    requestInfo.getPjetats(),
                                                                    requestInfo.getUserId(),
                                                                    requestInfo.getCreatedAt()
                                                            );
                                                        })
                                                )
                                )
                                .collectList()
                                .map(updatedList -> new PageSupport<>(
                                        updatedList,
                                        pageSupport.getNumber(),
                                        pageSupport.getSize(),
                                        pageSupport.getTotalElements()
                                ))
                )
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }



    @Override
    public Mono<Void> updateDispatchEtat(String idDispatch, Etat etat) {
        String baseUrl =servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch/"+idDispatch;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        etat.setLocalDateTime(LocalDateTime.now());
        return webClient.put()
                .uri(uriBuilder.toUriString())
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(etat))
                .retrieve()
                .bodyToMono(Void.class);
    }

    @Override
    public Mono<Void> updateEtatPjForDispatch(String idDispatch, Pjetat pjetat) {
        String baseUrl =servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch/update-pj-etat/"+idDispatch ;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        pjetat.setDate(LocalDateTime.now());
        return webClient.put()
                .uri(uriBuilder.toUriString())
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(pjetat))
                .retrieve()
                .bodyToMono(Void.class);
    }
    
    @Override
    public Mono<Dispatch> getDispatchByPj(String name) {
        String uri = servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch/pjname/" + name;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Dispatch.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }


//    @Override
//    public Mono<PageSupport<Dispatch>> getDispatchByNumMarcheOrEtatDispatchOrLotId(String numMarche, TypeDispatch typeDispatch, String lotId, int page, int size) {
//
//        String baseurl = servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch/search";
//
//        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(baseurl)
//                .queryParam("numMarche", numMarche)
//                .queryParam("typeDispatch", typeDispatch)
//                .queryParam("lotId", lotId)
//                .queryParam("page", page)
//                .queryParam("size", size)
//                .queryParam("sort", "string");
//
//        System.out.println("Request URL: " + uriBuilder.toUriString());
//
//        return webClient.get()
//                .uri(uriBuilder.toUriString())
//                .retrieve()
//                .bodyToMono(new ParameterizedTypeReference<PageSupport<Dispatch>>() {})
//                .doOnError(e -> System.err.println("Erreur lors de la récupération des données : " + e.getMessage())); // Log des erreurs éventuelles
//    }


//    @Override
//    public Mono<PageSupport<DispatchWithLot>> getDispatchByNumMarcheOrTypeDispatchOrEnterpriseName(String numMarche, TypeDispatch typeDispatch, String enterpriseName, int page, int size) {
//
//        String baseurl = servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch/search";
//
//        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(baseurl)
//                .queryParam("numMarche", numMarche)
//                .queryParam("typeDispatch", typeDispatch)
//                .queryParam("enterpriseName", enterpriseName)
//                .queryParam("page", page)
//                .queryParam("size", size)
//                .queryParam("sort", "string");
//
//        return webClient.get()
//                .uri(uriBuilder.toUriString())
//                .retrieve()
//                .bodyToMono(new ParameterizedTypeReference<PageSupport<Dispatch>>() {})
//                .flatMap(pageDispatch -> Flux.fromIterable(pageDispatch.getContent())
//                        .flatMap(dispatch ->
//                                getLotById(dispatch.getLotId())
//                                        .defaultIfEmpty(new Lot())
//                                        .map(lot -> new DispatchWithLot(dispatch, lot))
//                        )
//                        .collectList()
//                        .map(dispatchWithLots -> new PageSupport<>(
//                                dispatchWithLots,
//                                pageDispatch.getNumber(),
//                                pageDispatch.getSize(),
//                                pageDispatch.getTotalElements()
//                        ))
//                );
//    }

    @Override
    public Mono<PageSupport<DispatchWithLot>> getDispatchByNumMarcheOrTypeDispatchOrEnterpriseName(
            String numMarche, TypeDispatch typeDispatch, String enterpriseName, int page, int size) {

        String dispatchUrl = UriComponentsBuilder
                .fromUriString(servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch/search")
                .queryParam("numMarche", numMarche)
                .queryParam("typeDispatch", typeDispatch)
                .queryParam("page", page)
                .queryParam("size", size)
                .queryParam("sort", "string")
                .toUriString();

        Mono<PageSupport<Dispatch>> dispatchMono = webClient.get()
                .uri(dispatchUrl)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<Dispatch>>() {});

        if (enterpriseName == null || enterpriseName.isBlank()) {
            // Pas de filtre sur enterpriseName : retourner les dispatchs directement
            return dispatchMono.flatMap(pageDispatch ->
                    Flux.fromIterable(pageDispatch.getContent())
                            .flatMap(dispatch ->
                                    getLotById(dispatch.getLotId())
                                            .defaultIfEmpty(new Lot())
                                            .map(lot -> new DispatchWithLot(dispatch, lot))
                            )
                            .collectList()
                            .map(dispatchWithLots -> new PageSupport<>(
                                    dispatchWithLots,
                                    pageDispatch.getNumber(),
                                    pageDispatch.getSize(),
                                    pageDispatch.getTotalElements()
                            ))
            );
        } else {
            // Filtrer par enterpriseName aussi
            String lotUrl = servicesInstance.getLaunchingServiceInstanceUri()
                    + "/lots/find-by-enterprise-name/" + enterpriseName
                    + "?page=0&size=100&sort=string";

            Mono<PageSupport<Lot>> lotsMono = webClient.get()
                    .uri(lotUrl)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<PageSupport<Lot>>() {});

            return Mono.zip(dispatchMono, lotsMono)
                    .flatMap(tuple -> {
                        PageSupport<Dispatch> pageDispatch = tuple.getT1();
                        List<Lot> lots = tuple.getT2().getContent();
                        Set<String> lotIds = lots.stream().map(Lot::getId).collect(Collectors.toSet());

                        List<Dispatch> filteredDispatches = pageDispatch.getContent().stream()
                                .filter(d -> lotIds.contains(d.getLotId()))
                                .collect(Collectors.toList());

                        return Flux.fromIterable(filteredDispatches)
                                .flatMap(dispatch ->
                                        getLotById(dispatch.getLotId())
                                                .defaultIfEmpty(new Lot())
                                                .map(lot -> new DispatchWithLot(dispatch, lot))
                                )
                                .collectList()
                                .map(dispatchWithLots -> new PageSupport<>(
                                        dispatchWithLots,
                                        pageDispatch.getNumber(),
                                        pageDispatch.getSize(),
                                        dispatchWithLots.size()
                                ));
                    });
        }
    }






//    @Override
//    public Mono<PageSupport<DispatchWithLot>> getDispatchByNumMarcheOrEtatDispatchOrLotId(String numMarche, TypeDispatch typeDispatch, String lotId, int page, int size) {
//
//        String baseurl = servicesInstance.getEnterpriseServiceInstanceUri() + "/dispatch/search";
//
//        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(baseurl)
//                .queryParam("numMarche", numMarche)
//                .queryParam("typeDispatch", typeDispatch)
//                .queryParam("lotId", lotId)
//                .queryParam("page", page)
//                .queryParam("size", size)
//                .queryParam("sort", "string");
//
//        return webClient.get()
//                .uri(uriBuilder.toUriString())
//                .retrieve()
//                .bodyToMono(new ParameterizedTypeReference<PageSupport<Dispatch>>() {})
//                .flatMap(pageDispatch -> Flux.fromIterable(pageDispatch.getContent())
//                        .flatMap(dispatch ->
//                                getLotById(dispatch.getLotId())
//                                        .defaultIfEmpty(new Lot()) // en cas d'erreur ou si non trouvé
//                                        .map(lot -> new DispatchWithLot(dispatch, lot))
//                        )
//                        .collectList()
//                        .map(dispatchWithLots -> new PageSupport<>(
//                                dispatchWithLots,
//                                pageDispatch.getNumber(),
//                                pageDispatch.getSize(),
//                                pageDispatch.getTotalElements()
//                        ))
//                );
//    }





}
