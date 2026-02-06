package ma.provinceberkane.cp_myProject.PlanificationPhase;


import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhase;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhaseDto;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.Reference;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.TriggerElement;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Sector;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PlanningPhaseService {

  //  Mono<Object> getAll(String user,String idea, int page, int size);
  Mono<PageSupport<PlanningPhaseDto>> getAll(String user, String idea, int page, int siz);
    Mono<Void> save(PlanningPhase planningPhase);
    Mono<PlanningPhase> getById(String id);
    Flux<TriggerElement> getTriggerElements();
    Mono<TriggerElement> triggerElementSave(TriggerElement triggerElement);
    Flux<Sector> getSectors();

  Mono<PageSupport<PlanningPhaseDto>> getAllPlanificationByRole(RoleStatus role, String user, String idea,String phaseStatus, int page, int size);

  Flux<Reference> getReference();

  Mono<Reference> ReferenceSave(Reference reference);

  Mono<PageSupport<PlanningPhaseDto>> searchByType(String type, String idType,int page, int size, String typePM,String year);

  Mono<PlanningPhase> updatePlanning(String id);
}
