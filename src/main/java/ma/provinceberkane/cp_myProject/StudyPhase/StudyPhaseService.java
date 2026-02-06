package ma.provinceberkane.cp_myProject.StudyPhase;

import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.filePayload.StudyFile;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.TypeEnterprise;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.StudyType;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.PublicationType;
import ma.provinceberkane.cp_myProject._dto.studyPhase.StudyPhase;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.AddInfo;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.ConsistencyDetails;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.Journal;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.ProcurementMode;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface StudyPhaseService {

    Mono<StudyPhase> getById(String id);
    Mono<StudyPhase> getByComponentId(String idc);
    Mono<StudyPhase> studyPhaseSave(StudyPhase studyPhase);
    Flux<Journal> getJournals(List<PublicationType> labels);
    Mono<Journal> journalSave(Journal journal);
    Flux<Enterprise> getEnterprises(String ice,  List<TypeEnterprise> type);
    Mono<Enterprise> enterpriseSave(Enterprise enterprise);
    Flux<ProcurementMode> getProcurementModes(StudyType type) ;
    Mono<ProcurementMode> procurementModeSave(ProcurementMode procurementMode);
    Flux<ConsistencyDetails> getConsistencyDetails(StudyType type) ;
    Mono<ConsistencyDetails> ConsistencyDetailsSave(ConsistencyDetails consistencyDetails);
    Mono<StudyPhase> updateStudyPhase(String componentId, AddInfo addInfo);
    Mono<StudyFile> getFileStudy(String id);
    Mono<Void> deletePriceById(String id);

}
