package ma.provinceberkane.cp_myProject.ProgramingPhase;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import static org.springframework.web.reactive.function.BodyInserters.fromValue;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.ResponseMessage;
import ma.provinceberkane.cp_myProject._dto.filePayload.ProgrammingFile;
import ma.provinceberkane.cp_myProject._dto.filePayload.support.FoncierFile;
import ma.provinceberkane.cp_myProject._dto.programingPhase.ProgrammingPhase;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Administration;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Geolocation;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Imp_Budget;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.LandDetail;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.LandStatus;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Person;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Program;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.ProjectFramework;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.ProjectManager;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Sector;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.TypeOfService;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class ProgramingPhaseServiceImpl implements ProgramingPhaseService {
    private final ServicesInstance servicesInstance;
    WebClient webClient = WebClient.create();
    

        //     @RestController
        //     @RequestMapping("/api/mobile/programming")
        //     @RequiredArgsConstructor
        //     public class ProgrammingMobileController {

        //         private final ProgramingPhaseService programingPhaseService;

        //         @GetMapping("/documents/{componentId}")
        //         public Mono<ProgrammingFile> getDocumentsByComponentId(@PathVariable String componentId) {
        //             return programingPhaseService.getFileProgramming(componentId);
        //         }
        // }



    @Override
    public Mono<ProgrammingPhase> save(ProgrammingPhase programmingPhase) {
        return webClient.post()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/programming-phases")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(programmingPhase))
                .retrieve()
                .bodyToMono(ProgrammingPhase.class);
    }
    @Override
    public Mono<ProgrammingPhase> getByComponentId(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/programming-phases/by-component-id/" + id;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(ProgrammingPhase.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    //************************ Program ***********************
    @Override
    public Flux<Program> getPrograms() {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/programs";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Program.class);
    }

    //************************ Cadre Project - getProjectFramework ***********************
    @Override
    public Flux<ProjectFramework> getProjectFrameworks() {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/project-frameworks";

        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(ProjectFramework.class);
    }

    //************************ Type prestation - getTypeOfService***********************
    @Override
    public Flux<TypeOfService> getServiceTypes() {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/service-types";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(TypeOfService.class);
    }

    //************************ Sector ***********************
    @Override
    public Flux<Sector> getSectorsByServiceTypeId(String id) {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/sectors/by-service-type-id/" + id;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Sector.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    //********************* Project Manager ***********************
    @Override
    public Flux<ProjectManager> getProjectManagers() {
        String baseUrl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/project-managers";
        String uri = UriComponentsBuilder.fromUriString(baseUrl)
                .toUriString();
        return WebClient
                .builder()
                .baseUrl(uri)
                .build()
                .get()
                .retrieve()
                .bodyToFlux(ProjectManager.class);
    }

    @Override
    public Mono<ProjectManager> projectManagerSave(ProjectManager projectManager) {
        return webClient.post()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/project-managers")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(projectManager)
                .retrieve()
                .bodyToMono(ProjectManager.class);
    }

    //********************** Status Foncier ***********************
    @Override
    public Flux<LandStatus> getLandStatus() {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/land-status";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(LandStatus.class);
    }

    //********************** Person ***********************
    @Override
    public Flux<Person> getPersons(String enterpriseId, String administrationId, List<String> qualities) {
        String baseUrl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons";

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);

        if (qualities != null && !qualities.isEmpty()) {
            uriBuilder.queryParam("qualities", String.join(",", qualities));
        }

        if (enterpriseId != null && !enterpriseId.isBlank()) {
            uriBuilder.queryParam("enterpriseId", enterpriseId);
        }

        if (administrationId != null && !administrationId.isBlank()) {
            uriBuilder.queryParam("administrationId", administrationId);
        }
        String uri = uriBuilder.toUriString();
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(Person.class);
    }


    @Override
    public Mono<Person> personSave(Person person) {
        return webClient.post()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(person))
                .retrieve()
                .bodyToMono(Person.class);
    }

    @Override
    public Mono<ResponseMessage<List<Administration>>> getAdministrations() {
        String baseUrl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/administrations"; // Correct endpoint

        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<ResponseMessage<List<Administration>>>() {})
                .map(response -> new ResponseMessage<>("Success", response.object()));
    }

    @Override
    public Mono<Administration> administrationSave(Administration administration) {
        return webClient.post()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/administrations")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(administration)
                .retrieve()
                .bodyToMono(Administration.class);
    }


    //********************* Foncier ***********************
    @Override
    public Mono<LandDetail> landDetailSave(LandDetail landDetail) {
        return webClient.post()
                .uri(servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/land-details")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(landDetail)
                .retrieve()
                .bodyToMono(LandDetail.class);
    }

    //************************** Imp-budget**********************
    @Override
    public Flux<Imp_Budget> getImpBudget() {
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/imp-budget";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Imp_Budget.class);
    }


    //**************************file********************
    @Override
    public Mono<ProgrammingFile> getFileProgramming(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/programming-phases/by-component-id/" + id;

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(ProgrammingPhase.class)
                .flatMap(programming -> {
                    // Safe extraction of land details with null checks
                    List<LandDetail> landDetails = Optional.ofNullable(programming.getLandDetailDetails())
                            .orElse(Collections.emptyList());

                    List<FoncierFile> foncierFiles = landDetails.stream()
                            .map(landDetail -> {
                                String donationContract = null;
                                String leaseContract = null;
                                String contributionContract = null;
                                String exchangeContract = null;
                                String conventionalContract = null;

                                // Safe extraction of mobilization method label
                                String mobilizationLabel = Optional.ofNullable(landDetail)
                                        .map(LandDetail::getLandStatusModMobilisation)
                                        .map(mod -> mod.getMobilizationMethod())
                                        .map(method -> method.getLabel())
                                        .orElse(null);

                                // Safe extraction of attached document from other mobilization
                                String otherMobilizationDoc = Optional.ofNullable(landDetail)
                                        .map(LandDetail::getOtherMobilization)
                                        .map(om -> om.getOtherMobilizationInfo())
                                        .map(info -> info.getAttachedDocument())
                                        .orElse(null);

                                if ("Don".equals(mobilizationLabel)) {
                                    donationContract = otherMobilizationDoc;
                                }
                                if ("Location".equals(mobilizationLabel)) {
                                    leaseContract = otherMobilizationDoc;
                                }
                                if ("Contribution par dérogation".equals(mobilizationLabel)) {
                                    contributionContract = otherMobilizationDoc;
                                }
                                if ("Echange".equals(mobilizationLabel)) {
                                    exchangeContract = otherMobilizationDoc;
                                }
                                if ("Conventionné".equals(mobilizationLabel)) {
                                    conventionalContract = otherMobilizationDoc;
                                }

                                // Safe extraction of acquisition document
                                String acquisitionDoc = Optional.ofNullable(landDetail)
                                        .map(LandDetail::getAcquisition)
                                        .map(acq -> acq.getInfoAcquisition())
                                        .map(info -> info.getAttachedDocument())
                                        .orElse(null);

                                // Safe extraction of expropriation documents
                                String adminProcedureDoc = Optional.ofNullable(landDetail)
                                        .map(LandDetail::getExpropriation)
                                        .map(exp -> exp.getAdministrativeProcedure())
                                        .map(proc -> proc.getAttachedDocument())
                                        .orElse(null);

                                String judicialProcedureDoc = Optional.ofNullable(landDetail)
                                        .map(LandDetail::getExpropriation)
                                        .map(exp -> exp.getJudicialProcedure())
                                        .map(proc -> proc.getAttachedDocument())
                                        .orElse(null);

                                return new FoncierFile(
                                        landDetail != null ? landDetail.getLandTitle() : null,
                                        donationContract,
                                        leaseContract,
                                        contributionContract,
                                        exchangeContract,
                                        conventionalContract,
                                        acquisitionDoc,
                                        adminProcedureDoc,
                                        judicialProcedureDoc
                                );
                            })
                            .toList();

                    // Safe extraction of programming file documents
                    String contractDoc = Optional.ofNullable(programming.getContract())
                            .map(c -> c.getAttachedDocument())
                            .orElse(null);

                    String financialPlanDoc = Optional.ofNullable(programming.getFinancialPlan())
                            .map(fp -> fp.getAttachedDocument())
                            .orElse(null);

                    String delegatedCreditWorkDoc = Optional.ofNullable(programming.getDelegatedCredit())
                            .map(dc -> dc.getAttachedDocumentWork())
                            .orElse(null);

                    String delegatedCreditStudyDoc = Optional.ofNullable(programming.getDelegatedCredit())
                            .map(dc -> dc.getAttachedDocumentStudy())
                            .orElse(null);

                    String constructionPermitDoc = Optional.ofNullable(programming.getConstructionPermit())
                            .map(cp -> cp.getAttachedDocuments())
                            .orElse(null);

                    ProgrammingFile programmingFile = new ProgrammingFile(
                            foncierFiles,
                            contractDoc,
                            financialPlanDoc,
                            delegatedCreditWorkDoc,
                            delegatedCreditStudyDoc,
                            constructionPermitDoc
                    );

                    return Mono.just(programmingFile);
                });
    }

    @Override
    public Mono<Geolocation> getGeolocationByComponentId(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/programming-phases/geolocation-by-component-id/" + id;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Geolocation.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

}

