package ma.provinceberkane.cp_myProject.StudyPhase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.common.MessageResponse;
import ma.provinceberkane.cp_myProject._dto.filePayload.StudyFile;
import ma.provinceberkane.cp_myProject._dto.studyPhase.StudyPhase;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.PublicationType;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.StudyType;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.TypeEnterprise;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.ConsistencyDetails;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.Journal;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.ProcurementMode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/cp-my-project/study-phases")
@RequiredArgsConstructor
public class StudyPhaseController {
    private final StudyPhaseService studyPhaseService;


    @GetMapping("/{id}")
    public ResponseEntity<Mono<StudyPhase>> getById(@PathVariable String id) {
        return new ResponseEntity<>(studyPhaseService.getById(id), HttpStatus.OK);
    }

    @GetMapping("/by-component-id/{id}")
    public ResponseEntity<Mono<StudyPhase>> getByComponentId(@PathVariable String id) {
        return ResponseEntity.ok(studyPhaseService.getByComponentId(id));
    }

    @PostMapping
    public Mono<StudyPhase>studyPhaseSave(@RequestBody StudyPhase studyPhase) {
        return studyPhaseService.studyPhaseSave(studyPhase);
    }

    @GetMapping("/journals")
    public ResponseEntity<Flux<Journal>> getJournals(@RequestParam(value = "types", required = false) List<PublicationType> types) {
        return new ResponseEntity<>(studyPhaseService.getJournals(types), HttpStatus.OK);
    }

    @PostMapping("/journals")
    public Mono<ResponseEntity<Journal>> journalSave(@RequestBody Journal journal) {
        return studyPhaseService.journalSave(journal).map(savedJournal -> ResponseEntity.status(HttpStatus.CREATED).body(savedJournal));
    }

    @GetMapping("/enterprises")
    public ResponseEntity<Flux<Enterprise>> getEnterprises(@RequestParam(value = "ice", required = false) String ice, @RequestParam(value = "types", required = false) List<TypeEnterprise> type) {
        return new ResponseEntity<>(studyPhaseService.getEnterprises(ice, type), HttpStatus.OK);

    }

    @PostMapping("/enterprises")
    public Mono<ResponseEntity<Enterprise>> saveEnterprise(@RequestBody Enterprise enterprise) {
        return studyPhaseService.enterpriseSave(enterprise).map(savedEnterprise -> ResponseEntity.status(HttpStatus.CREATED).body(savedEnterprise));
    }

    @GetMapping("/procurement-modes")
    public ResponseEntity<Flux<ProcurementMode>> getProcurementModes(@RequestParam("type") StudyType type) {
        return new ResponseEntity<>(studyPhaseService.getProcurementModes(type), HttpStatus.OK);

    }

    @PostMapping("/procurement-modes")
    public Mono<ResponseEntity<ProcurementMode>> procurementModeSave(@RequestBody ProcurementMode procurementMode) {
        return studyPhaseService.procurementModeSave(procurementMode).map(savedProcurementMode -> ResponseEntity.status(HttpStatus.CREATED).body(savedProcurementMode));
    }

    @GetMapping("/consistency-details")
    public ResponseEntity<Flux<ConsistencyDetails>> getConsistencyDetails(@RequestParam("type") StudyType type) {
        return ResponseEntity.ok(studyPhaseService.getConsistencyDetails(type));
    }

    @PostMapping("/consistency-details")
    public Mono<ResponseEntity<ConsistencyDetails>> consistencyDetailsSave(@RequestBody ConsistencyDetails consistencyDetails) {
        return studyPhaseService.ConsistencyDetailsSave(consistencyDetails)
                .map(savedConsistencyDetails -> ResponseEntity.status(HttpStatus.CREATED).body(savedConsistencyDetails));
    }

    //******************************** file ****************
    @Operation(summary = "Get study phase File by component ID", description = "Retrieve a study phase File by component ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = StudyPhase.class)))
    @GetMapping("/get-file-study/{id}")
    public Mono<StudyFile> getFileStudy(
            @Parameter(description = "ID of the component", required = true)
            @PathVariable String id) {
        return studyPhaseService.getFileStudy(id);
    }
    @Operation(summary = "Delete a price by ID", description = "Delete a price from the system using its ID.")
    @ApiResponse(responseCode = "200", description = "Sortie deleted successfully",
            content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    @ApiResponse(responseCode = "404", description = "Sortie not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @DeleteMapping("/delete-price/{id}")
    public Mono<Void> deleteById(
            @Parameter(description = "ID of the Sortie to be deleted", required = true)
            @PathVariable String id) {
        return studyPhaseService.deletePriceById(id);
    }

}
