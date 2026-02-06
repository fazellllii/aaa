package ma.provinceberkane.cp_myProject.ProgramingPhase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.ResponseMessage;
import ma.provinceberkane.cp_myProject._dto.filePayload.ProgrammingFile;
import ma.provinceberkane.cp_myProject._dto.programingPhase.ProgrammingPhase;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.List;

@RestController
@RequestMapping("/api/cp-my-project/programming-phases")
@RequiredArgsConstructor
@Tag(name = "Programming Phases", description = "API for managing programming phases, persons, project managers, sectors, service types, programs, project frameworks, land status, land details and impact budget.")
public class ProgramingPhaseController {

    private final ProgramingPhaseService programingPhaseService;

    //********************* Programing Phase ***********************
    @Operation(summary = "Save a programing phase", description = "Create and save a new programing phase.")
    @ApiResponse(responseCode = "201", description = "Programing phase saved successfully", content = @Content(schema = @Schema(implementation = ProgrammingPhase.class)))
    @PostMapping
    public Mono<ResponseEntity<ProgrammingPhase>> save(@RequestBody ProgrammingPhase programmingPhase) {
        return programingPhaseService.save(programmingPhase).map(savedProgramingPhase -> ResponseEntity.status(HttpStatus.CREATED).body(savedProgramingPhase));
    }

    @Operation(summary = "Get programing phase by component ID", description = "Retrieve a programing phase by component ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = ProgrammingPhase.class)))
    @GetMapping("/by-component-id/{id}")
    public Mono<ProgrammingPhase> getByComponentId(
            @Parameter(description = "ID of the component", required = true)
            @PathVariable String id) {
        return programingPhaseService.getByComponentId(id);
    }

    @Operation(summary = "Get a list of persons", description = "Get a list of persons based on optional filters such as enterprise ID, administration ID, and qualities.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Person.class)))
    @GetMapping("/persons")
    public ResponseEntity<Flux<Person>> getPersons(@RequestParam(value = "enterpriseId", required = false) String enterpriseId, @RequestParam(value = "administrationId", required = false) String administrationId, @RequestParam(value = "qualities", required = false) List<String> qualities) {
        return ResponseEntity.ok(programingPhaseService.getPersons(enterpriseId,administrationId ,qualities ));
    }

    @Operation(summary = "Save a new person", description = "Creates a new person.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Person.class)))
    @PostMapping("/persons")
    public Mono<ResponseEntity<Person>> personSave(@RequestBody Person person) {
        return programingPhaseService.personSave(person)
                .map(messageResponse -> ResponseEntity.status(HttpStatus.CREATED).body(messageResponse));
    }

    @Operation(summary = "Get all administrations", description = "Retrieves a list of all administrations.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = ResponseMessage.class)))
    @GetMapping("/administrations")
    public ResponseEntity<Mono<ResponseMessage<List<Administration>>>> getAdministrations() {
        return ResponseEntity.ok(programingPhaseService.getAdministrations());
    }


    @Operation(summary = "Save a new administration", description = "Creates a new administration.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Administration.class)))
    @PostMapping("/administrations")
    public Mono<ResponseEntity<Administration>> administrationSave(@RequestBody Administration administration) {
        return programingPhaseService.administrationSave(administration)
                .map(savedAdministration -> ResponseEntity.status(HttpStatus.CREATED).body(savedAdministration));
    }

    @Operation(summary = "Get all project managers", description = "Retrieves a list of all project managers.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = ProjectManager.class)))
    @GetMapping("/project-managers")
    public ResponseEntity<Flux<ProjectManager>> getProjectManagers() {
        return ResponseEntity.ok(programingPhaseService.getProjectManagers());
    }

    @Operation(summary = "Save a new project manager", description = "Creates a new project manager.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = ProjectManager.class)))
    @PostMapping("/project-managers")
    public Mono<ResponseEntity<ProjectManager>> projectManagerSave(@RequestBody ProjectManager projectManager) {
        return programingPhaseService.projectManagerSave(projectManager)
                .map(savedProjectManager -> ResponseEntity.status(HttpStatus.CREATED).body(savedProjectManager));
    }

    @Operation(summary = "Get sectors by service type ID", description = "Get all sectors associated with a specific service type ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Sector.class)))
    @GetMapping("/sectors/by-service-type-id/{id}")
    public Flux<Sector> getSectorsByServiceTypeId(@PathVariable String id) {
        return programingPhaseService.getSectorsByServiceTypeId(id);
    }

    //*********************** Type Prestation ********************
    @Operation(summary = "Get all service types", description = "Get a list of all service types.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = TypeOfService.class)))
    @GetMapping("/service-types")
    public ResponseEntity<Flux<TypeOfService>> getServiceTypes() {
        return ResponseEntity.ok(programingPhaseService.getServiceTypes());
    }

    //*********************** programme ********************
    @Operation(summary = "Get all programs", description = "Get a list of all programs.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Program.class)))
    @GetMapping("/programs")
    public ResponseEntity<Flux<Program>> getPrograms() {
        return ResponseEntity.ok(programingPhaseService.getPrograms());
    }

    //*********************** project frameworks - Cadre Project ********************
    @Operation(summary = "Get all project frameworks", description = "Get a list of all project frameworks.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = ProjectFramework.class)))
    @GetMapping("/project-frameworks")
    public ResponseEntity<Flux<ProjectFramework>> getProjectFrameworks() {
        return ResponseEntity.ok(programingPhaseService.getProjectFrameworks());
    }

    //************************* status Foncier - Land Status ***************************
    @Operation(summary = "Get all land status", description = "Get a list of all land status.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = LandStatus.class)))
    @GetMapping("/land-status")
    public ResponseEntity<Flux<LandStatus>> getLandStatus() {
        return ResponseEntity.ok(programingPhaseService.getLandStatus());
    }
    //********************* Foncier - land detail ***********************
    @Operation(summary = "Save Land Details", description = "Creates a new land detail.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = LandDetail.class)))
    @PostMapping("/land-details")
    public Mono<ResponseEntity<LandDetail>> landDetailSave(@RequestBody LandDetail landDetail) {
        return programingPhaseService.landDetailSave(landDetail)
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved));
    }
    //********************** Imp-budget ***********************
    @Operation(summary = "Get all Impact Budget", description = "Get a list of all Impact Budget.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Imp_Budget.class)))
    @GetMapping("/get-imp-budget")
    public ResponseEntity<Flux<Imp_Budget>> getImpBudget() {
        try {
            return ResponseEntity.ok(programingPhaseService.getImpBudget());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Flux.error(e));
        }
    }

//******************************** file ****************
    @Operation(summary = "Get programing phase File by component ID", description = "Retrieve a programing phase File by component ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = ProgrammingPhase.class)))
    @GetMapping("/get-fileProgramming/{id}")
    public Mono<ProgrammingFile> getFileProgramming(
            @Parameter(description = "ID of the component", required = true)
            @PathVariable String id) {
        return programingPhaseService.getFileProgramming(id);
    }

    @Operation(summary = "Get geolocation by component ID", description = "Retrieve a geolocation by component ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Geolocation.class)))
    @GetMapping("/geolocation-by-component-id/{id}")
    public Mono<Geolocation> getGeolocationByComponentId(
            @Parameter(description = "ID of the component", required = true)
            @PathVariable String id) {
        return programingPhaseService.getGeolocationByComponentId(id);
    }


}
