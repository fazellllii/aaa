package ma.provinceberkane.cp_myProject.StudyPhase;

import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.filePayload.StudyFile;
import ma.provinceberkane.cp_myProject._dto.filePayload.support.ModePassationFile;
import ma.provinceberkane.cp_myProject._dto.studyPhase.StudyPhase;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.PublicationType;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.StudyType;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.TypeEnterprise;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.*;
import ma.provinceberkane.cp_myProject._exception.ApiException;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.springframework.web.reactive.function.BodyInserters.fromValue;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class StudyPhaseServiceImp implements StudyPhaseService {
    private final ServicesInstance servicesInstance;

    WebClient webClient = WebClient.create();

    @Override
    public Mono<StudyPhase> getByComponentId(String id) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/by-component-id/" + id;
        String uri = UriComponentsBuilder.fromUriString(baseUrl).toUriString();
        return WebClient.builder().baseUrl(uri).build().get().retrieve().bodyToMono(StudyPhase.class);
    }

    @Override
    public Mono<StudyPhase> getById(String id) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/by-id/" + id;
        String uri = UriComponentsBuilder.fromUriString(baseUrl).toUriString();
        return WebClient.builder().baseUrl(uri).build().get().retrieve().bodyToMono(StudyPhase.class);
    }

    @Override
    public Mono<StudyPhase> studyPhaseSave(StudyPhase studyPhase) {


        return webClient.post().uri(servicesInstance.getStudyServiceInstanceUri()+"/save")
                .contentType(MediaType.APPLICATION_JSON).body(fromValue(studyPhase))
                .retrieve()
                .bodyToMono(StudyPhase.class);

    }

    @Override
    public Flux<Enterprise> getEnterprises(String ice, List<TypeEnterprise> types) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/enterprises";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
         if (ice != null) {
            uriBuilder.queryParam("ice", ice);
        }
        if (types != null && !types.isEmpty()) {
            uriBuilder.queryParam("types", types);
        }
        String uri = uriBuilder.toUriString();
        return webClient.get().uri(uri).retrieve().bodyToFlux(Enterprise.class);// Log the error
    }

    @Override
    public Mono<Enterprise> enterpriseSave(Enterprise enterprise) {
        return webClient.post().uri(servicesInstance.getStudyServiceInstanceUri() + "/enterprises").contentType(MediaType.APPLICATION_JSON).body(fromValue(enterprise)).retrieve().bodyToMono(Enterprise.class);
    }

    @Override
    public Flux<Journal> getJournals(List<PublicationType> types) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/journals";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        if (types != null && !types.isEmpty()) {
            uriBuilder.queryParam("types", types);

        }
        String uri = uriBuilder.toUriString();
        return webClient.get().uri(uri).retrieve().bodyToFlux(Journal.class);
    }

    @Override
    public Mono<Journal> journalSave(Journal journal) {
        return webClient.post().uri(servicesInstance.getStudyServiceInstanceUri() + "/journals").contentType(MediaType.APPLICATION_JSON).body(fromValue(journal)).retrieve().bodyToMono(Journal.class);
    }


    @Override
    public Flux<ProcurementMode> getProcurementModes(StudyType type) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/procurement-modes";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        if (type != null) {
            uriBuilder.queryParam("type", type);
        }
        String uri = uriBuilder.toUriString();
        return WebClient.builder().baseUrl(uri).build().get().retrieve().bodyToFlux(ProcurementMode.class);// Log the error
    }

    @Override
    public Mono<ProcurementMode> procurementModeSave(ProcurementMode procurementMode) {
        return webClient.post().uri(servicesInstance.getStudyServiceInstanceUri() + "/procurement-modes").contentType(MediaType.APPLICATION_JSON).body(fromValue(procurementMode)).retrieve().bodyToMono(ProcurementMode.class);
    }

    @Override
    public Flux<ConsistencyDetails> getConsistencyDetails(StudyType type) {
        String baseUrl = servicesInstance.getStudyServiceInstanceUri() + "/consistency-details";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        if (type != null) {
            uriBuilder.queryParam("type", type);
        }
        String uri = uriBuilder.toUriString();
        return WebClient.builder().baseUrl(uri).build().get().retrieve().bodyToFlux(ConsistencyDetails.class);// Log the error
    }

    @Override
    public Mono<ConsistencyDetails> ConsistencyDetailsSave(ConsistencyDetails consistencyDetails) {
        return webClient.post().uri(servicesInstance.getStudyServiceInstanceUri() + "/consistency-details").contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(consistencyDetails)).retrieve().bodyToMono(ConsistencyDetails.class);
    }


    @Override
    public Mono<StudyPhase> updateStudyPhase(String componentId, AddInfo addInfo) {
        return webClient.post().uri(servicesInstance.getStudyServiceInstanceUri() + "/" + componentId + "/add-info").contentType(MediaType.APPLICATION_JSON).body(fromValue(addInfo)).retrieve().bodyToMono(StudyPhase.class);// Log the error++
    }

    //**************************file********************
    @Override
    public Mono<StudyFile> getFileStudy(String id) {
        String uri = servicesInstance.getStudyServiceInstanceUri() + "/by-component-id/"+id;

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(StudyPhase.class)
                .flatMap(study -> {
                    List<ModePassationFile> modePassationFiles = study.getInfos().stream()
                            .map(info -> {
                                String tenderFileAttachmentAOR = null;
                                String cpsAttachmentAOR = null;
                                String bidSheetAttachmentAOR = null;
                                String tenderFileAttachmentAOO = null;
                                String cpsAttachmentAOO = null;
                                String bidSheetAttachmentAOO = null;
                                String amountAttachment = null;
                                String type = null;

                                if (StudyType.TOPOGRAPHER.equals(info.getStudyType())) {
                                    tenderFileAttachmentAOR = (info.getAor() != null) ? info.getAor().getTenderFileAttachment() : null;
                                    cpsAttachmentAOR =(info.getAor() != null) ? info.getAor().getCpsAttachment():null;
                                    bidSheetAttachmentAOR = (info.getAor() != null) ? info.getAor().getBidSheetAttachment():null;
                                    tenderFileAttachmentAOO = (info.getAoo() != null) ?info.getAoo().getTenderFileAttachment():null;
                                    cpsAttachmentAOO = (info.getAoo() != null) ? info.getAoo().getCpsAttachment():null;
                                    bidSheetAttachmentAOO =(info.getAoo() != null) ? info.getAoo().getBidSheetAttachment():null;
                                    amountAttachment = (info.getBc() != null) ?info.getBc().getAmountAttachment():null;
                                    type = "TOPOGRAPHER";

                                }
                                if (StudyType.LABORATORY.equals(info.getStudyType())) {
                                    tenderFileAttachmentAOR = (info.getAor() != null) ? info.getAor().getTenderFileAttachment() : null;
                                    cpsAttachmentAOR =(info.getAor() != null) ? info.getAor().getCpsAttachment():null;
                                    bidSheetAttachmentAOR = (info.getAor() != null) ? info.getAor().getBidSheetAttachment():null;
                                    tenderFileAttachmentAOO = (info.getAoo() != null) ?info.getAoo().getTenderFileAttachment():null;
                                    cpsAttachmentAOO = (info.getAoo() != null) ? info.getAoo().getCpsAttachment():null;
                                    bidSheetAttachmentAOO =(info.getAoo() != null) ? info.getAoo().getBidSheetAttachment():null;
                                    amountAttachment = (info.getBc() != null) ?info.getBc().getAmountAttachment():null;
                                    type = "LABORATORY";
                                }
                                if (StudyType.CONTROL_OFFICE.equals(info.getStudyType())) {
                                    tenderFileAttachmentAOR = (info.getAor() != null) ? info.getAor().getTenderFileAttachment() : null;
                                    cpsAttachmentAOR =(info.getAor() != null) ? info.getAor().getCpsAttachment():null;
                                    bidSheetAttachmentAOR = (info.getAor() != null) ? info.getAor().getBidSheetAttachment():null;
                                    tenderFileAttachmentAOO = (info.getAoo() != null) ?info.getAoo().getTenderFileAttachment():null;
                                    cpsAttachmentAOO = (info.getAoo() != null) ? info.getAoo().getCpsAttachment():null;
                                    bidSheetAttachmentAOO =(info.getAoo() != null) ? info.getAoo().getBidSheetAttachment():null;
                                    amountAttachment = (info.getBc() != null) ?info.getBc().getAmountAttachment():null;
                                    type = "CONTROL_OFFICE";
                                }
                                if (StudyType.ENGINEERING_BUREAU.equals(info.getStudyType())) {
                                    tenderFileAttachmentAOR = (info.getAor() != null) ? info.getAor().getTenderFileAttachment() : null;
                                    cpsAttachmentAOR =(info.getAor() != null) ? info.getAor().getCpsAttachment():null;
                                    bidSheetAttachmentAOR = (info.getAor() != null) ? info.getAor().getBidSheetAttachment():null;
                                    tenderFileAttachmentAOO = (info.getAoo() != null) ?info.getAoo().getTenderFileAttachment():null;
                                    cpsAttachmentAOO = (info.getAoo() != null) ? info.getAoo().getCpsAttachment():null;
                                    bidSheetAttachmentAOO =(info.getAoo() != null) ? info.getAoo().getBidSheetAttachment():null;
                                    amountAttachment = (info.getBc() != null) ?info.getBc().getAmountAttachment():null;
                                    type = "ENGINEERING_BUREAU";
                                }
                                if (StudyType.COORDINATOR.equals(info.getStudyType())) {
                                    tenderFileAttachmentAOR = (info.getAor() != null) ? info.getAor().getTenderFileAttachment() : null;
                                    cpsAttachmentAOR =(info.getAor() != null) ? info.getAor().getCpsAttachment():null;
                                    bidSheetAttachmentAOR = (info.getAor() != null) ? info.getAor().getBidSheetAttachment():null;
                                    tenderFileAttachmentAOO = (info.getAoo() != null) ?info.getAoo().getTenderFileAttachment():null;
                                    cpsAttachmentAOO = (info.getAoo() != null) ? info.getAoo().getCpsAttachment():null;
                                    bidSheetAttachmentAOO =(info.getAoo() != null) ? info.getAoo().getBidSheetAttachment():null;
                                    amountAttachment = (info.getBc() != null) ?info.getBc().getAmountAttachment():null;
                                    type = "COORDINATOR";
                                } if (StudyType.AMO.equals(info.getStudyType())) {
                                    tenderFileAttachmentAOR = (info.getAor() != null) ? info.getAor().getTenderFileAttachment() : null;
                                    cpsAttachmentAOR =(info.getAor() != null) ? info.getAor().getCpsAttachment():null;
                                    bidSheetAttachmentAOR = (info.getAor() != null) ? info.getAor().getBidSheetAttachment():null;
                                    tenderFileAttachmentAOO = (info.getAoo() != null) ?info.getAoo().getTenderFileAttachment():null;
                                    cpsAttachmentAOO = (info.getAoo() != null) ? info.getAoo().getCpsAttachment():null;
                                    bidSheetAttachmentAOO =(info.getAoo() != null) ? info.getAoo().getBidSheetAttachment():null;
                                    amountAttachment = (info.getBc() != null) ?info.getBc().getAmountAttachment():null;
                                    type = "AMO";
                                }
                                if (StudyType.ARCHITECT.equals(info.getStudyType())) {
                                    tenderFileAttachmentAOR = (info.getAor() != null) ? info.getAor().getTenderFileAttachment() : null;
                                    cpsAttachmentAOR =(info.getAor() != null) ? info.getAor().getCpsAttachment():null;
                                    bidSheetAttachmentAOR = (info.getAor() != null) ? info.getAor().getBidSheetAttachment():null;
                                    tenderFileAttachmentAOO = (info.getAoo() != null) ?info.getAoo().getTenderFileAttachment():null;
                                    cpsAttachmentAOO = (info.getAoo() != null) ? info.getAoo().getCpsAttachment():null;
                                    bidSheetAttachmentAOO =(info.getAoo() != null) ? info.getAoo().getBidSheetAttachment():null;
                                    amountAttachment = (info.getBc() != null) ?info.getBc().getAmountAttachment():null;
                                    type = "ARCHITECT";
                                }



                                return new ModePassationFile(
                                        tenderFileAttachmentAOR,
                                        cpsAttachmentAOR ,
                                        bidSheetAttachmentAOR ,
                                        tenderFileAttachmentAOO ,
                                        cpsAttachmentAOO,
                                        bidSheetAttachmentAOO ,
                                        amountAttachment,
                                        type

                                );
                            })
                            .toList();

                    StudyFile studyFile = new StudyFile(
                            modePassationFiles,
                            (study.getArchitect()!= null ) ?  (study.getArchitect().getCompetition()!= null ) ? study.getArchitect().getCompetition().getLastPageContractFile():null:null,
                            (study.getArchitect() != null) ?(study.getArchitect().getCompetition()!= null ) ? study.getArchitect().getCompetition().getTenderFileAttachment():null:null,
                            (study.getArchitect()!= null ) ?  (study.getArchitect().getConsultation()!= null ) ?  study.getArchitect().getConsultation().getLastPageContractFile():null:null,
                            (study.getArchitect()!= null ) ? (study.getArchitect().getConsultation()!= null ) ?   study.getArchitect().getConsultation().getTenderFileAttachment():null:null

                    );

                    return Mono.just(studyFile);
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
                                .flatMap(errorMessage -> Mono.error(new ApiException("Error during deletion: " + errorMessage)));
                    }
                }).onErrorResume(e -> {
                    // Log or handle the error here
                    System.err.println("Error occurred: " + e.getMessage());
                    return Mono.error(new ApiException("Failed to delete lot: " + e.getMessage()));
                }).then();
    }



}
