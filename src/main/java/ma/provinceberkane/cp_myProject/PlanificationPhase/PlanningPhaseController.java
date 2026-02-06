package ma.provinceberkane.cp_myProject.PlanificationPhase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.MessageResponse;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhase;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhaseDto;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.PhaseStatus;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.Reference;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.TriggerElement;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Sector;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import static ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus.Suivi_Dgnti;

@RestController
@RequestMapping("/api/cp-my-project/planning-phases")
@RequiredArgsConstructor
@Tag(name = "Planning Phases", description = "API for managing planning phases and trigger elements.")
public class PlanningPhaseController {

    private final PlanningPhaseService planningPhaseService;

    @Operation(summary = "Get all planning phases", description = "Retrieve all planning phases with optional filtering by idea and pagination.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Object.class)))
    @GetMapping
    public Mono<PageSupport<PlanningPhaseDto>> getAll(
            @Parameter(description = "Filter by idea") @RequestParam(name = "user", required = false) String user,
            @RequestParam(name = "idea", required = false) String idea,
            @Parameter(description = "Page number for pagination", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size for pagination", example = "10") @RequestParam(name = "size", defaultValue = "10") int size) {
        return planningPhaseService.getAll(user, idea, page, size);
    }

    @Operation(summary = "Save a planning phase", description = "Create and save a new planning phase.")
    @ApiResponse(responseCode = "201", description = "Planning phase saved successfully", content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    @PostMapping
    public Mono<ResponseEntity<MessageResponse>> save(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Planning phase details", required = true) @RequestBody PlanningPhase planningPhase) {
        return planningPhaseService.save(planningPhase)
                .then(Mono.fromCallable(() -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(new MessageResponse("Planning phase saved successfully"))));
    }

    @Operation(summary = "Get planning phase by ID", description = "Retrieve a planning phase by its unique ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = PlanningPhase.class)))
    @GetMapping("/{id}")
    public Mono<PlanningPhase> getById(
            @Parameter(description = "ID of the planning phase", required = true) @PathVariable String id) {
        return planningPhaseService.getById(id);
    }

    @Operation(summary = "Get all trigger elements", description = "Retrieve all trigger elements.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TriggerElement.class))))
    @GetMapping("/trigger-elements")
    public ResponseEntity<Flux<TriggerElement>> getTriggerElements() {
        return ResponseEntity.ok(planningPhaseService.getTriggerElements());
    }

    @Operation(summary = "Save a trigger element", description = "Create and save a new trigger element.")
    @ApiResponse(responseCode = "201", description = "Trigger element saved successfully", content = @Content(schema = @Schema(implementation = TriggerElement.class)))
    @PostMapping("/trigger-elements")
    public Mono<ResponseEntity<TriggerElement>> saveTriggerElement(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Trigger element details", required = true) @RequestBody TriggerElement triggerElement) {
        return planningPhaseService.triggerElementSave(triggerElement)
                .map(savedTrigger -> ResponseEntity.status(HttpStatus.CREATED).body(savedTrigger));
    }

    @Operation(summary = "Get all sectors", description = "Retrieve all sectors.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Sector.class))))
    @GetMapping("/sectors")
    public ResponseEntity<Flux<Sector>> getSectors() {
        return ResponseEntity.ok(planningPhaseService.getSectors());
    }

    @Operation(summary = "Get all planning phases", description = "Retrieve all planning phases with optional filtering by idea and pagination.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Object.class)))
    @GetMapping("/get-all-planning-by-role")
    public Mono<PageSupport<PlanningPhaseDto>> getAllPlanificationByRole(
            @Parameter(description = "Filter by role") @RequestParam(name = "role", required = false) RoleStatus role,
            @RequestParam(name = "user", required = false) String user,
            @RequestParam(name = "idea", required = false) String idea,
            @RequestParam(name = "phaseStatus", required = false) PhaseStatus phaseStatus,
            @Parameter(description = "Page number for pagination", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size for pagination", example = "10") @RequestParam(name = "size", defaultValue = "10") int size) {
        if (Suivi_Dgnti.equals(role)) {
            return planningPhaseService.getAll(null, idea, page, size);
        } else {
            String phaseStatusName = phaseStatus != null ? phaseStatus.name() : null;
            return planningPhaseService.getAllPlanificationByRole(role, user, idea, phaseStatusName, page, size);
        }
    }

    @Operation(summary = "Get all references", description = "Retrieve all references.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TriggerElement.class))))
    @GetMapping("/get-reference")
    public ResponseEntity<Flux<Reference>> getReference() {
        return ResponseEntity.ok(planningPhaseService.getReference());
    }

    @Operation(summary = "Save a references", description = "Create and save a new references.")
    @ApiResponse(responseCode = "201", description = "references saved successfully", content = @Content(schema = @Schema(implementation = Reference.class)))
    @PostMapping("/save-reference")
    public Mono<ResponseEntity<Reference>> saveReference(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Reference details", required = true) @RequestBody Reference reference) {
        return planningPhaseService.ReferenceSave(reference)
                .map(savedReference -> ResponseEntity.status(HttpStatus.CREATED).body(savedReference));
    }

    @GetMapping("/search")
    public Mono<PageSupport<PlanningPhaseDto>> search(@RequestParam String type,
            @RequestParam(name = "idType", required = false) String idType,
            @Parameter(description = "Page number for pagination", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size for pagination", example = "10") @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "typePM", required = false) String typePM,
            @RequestParam(name = "year", required = false) String year) {
        return planningPhaseService.searchByType(type, idType, page, size, typePM, year);
    }

    @Operation(summary = "update planning phase by ID", description = "update a planning phase by its unique ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = PlanningPhase.class)))
    @PutMapping("update-planning/{id}")
    public Mono<PlanningPhase> updatePlanning(
            @Parameter(description = "ID of the planning phase", required = true) @PathVariable String id) {
        return planningPhaseService.updatePlanning(id);
    }

}
