package ma.provinceberkane.cp_myProject.ProgramingPhase;

import java.util.List;

import ma.provinceberkane.cp_myProject._dto.common.ResponseMessage;
import ma.provinceberkane.cp_myProject._dto.filePayload.ProgrammingFile;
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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProgramingPhaseService {

    Mono<ProgrammingPhase> save(ProgrammingPhase programmingPhase);
    Mono<ProgrammingPhase> getByComponentId(String id);
    Flux<Program> getPrograms();
    Flux<ProjectFramework> getProjectFrameworks();
    Flux<TypeOfService> getServiceTypes();
    Flux<Sector> getSectorsByServiceTypeId(String id);
    Flux<LandStatus> getLandStatus();
    Flux<Person> getPersons(String enterpriseId, String administrationId, List<String> qualities);
    Mono<Person> personSave(Person person);
    Flux<Imp_Budget> getImpBudget();
    Mono<ProjectManager> projectManagerSave(ProjectManager projectManager);
    Flux<ProjectManager> getProjectManagers();

    Mono<ResponseMessage<List<Administration>>> getAdministrations();

    Mono<Administration> administrationSave(Administration administration);

    Mono<LandDetail> landDetailSave(LandDetail landDetail);

    //**************************file********************
    Mono<ProgrammingFile> getFileProgramming(String id);

    Mono<Geolocation> getGeolocationByComponentId(String id);
}
