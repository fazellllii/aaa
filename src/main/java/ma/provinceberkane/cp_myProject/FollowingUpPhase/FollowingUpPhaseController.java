package ma.provinceberkane.cp_myProject.FollowingUpPhase;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.common.MessageResponse;
import ma.provinceberkane.cp_myProject._dto.filePayload.FollowingUpFile;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.FollowingUp;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.EtatSortie;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.VisitType;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.FollowingUpObject;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.LotDto;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Motif;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Observation;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.PhaseResponse;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Recommendation;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Sortie;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieDto;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieResponse;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieWithPriceSchedule;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.SortieWithTechnicianAndLot;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.StatusOrderService;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Person;
import ma.provinceberkane.cp_myProject._exception.ApiException;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/cp-my-project/following-up-phases")
@RequiredArgsConstructor
@Tag(name = "Following Up Phases", description = "APIs for managing the following-up phases.")
public class FollowingUpPhaseController {

    private final FollowingUpPhaseService followingUpService;

    @Operation(summary = "Get all following-up phases", description = "Retrieve all following-up phases from the system.")
    @ApiResponse(responseCode = "200", description = "Successful response",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = FollowingUp.class))))
    @GetMapping
    public ResponseEntity<Flux<FollowingUp>> getAll() {
        return ResponseEntity.ok(followingUpService.getAll());
    }

    @Operation(summary = "Get following-up phase by ID", description = "Retrieve a specific following-up phase by its unique ID.")
    @ApiResponse(responseCode = "200", description = "Successful response",
            content = @Content(schema = @Schema(implementation = FollowingUp.class)))
    @GetMapping("/{id}")
    public ResponseEntity<Mono<FollowingUp>> getById(
            @Parameter(description = "ID of the following-up phase", required = true)
            @PathVariable String id) {
        return ResponseEntity.ok(followingUpService.getById(id));

    }

    @Operation(summary = "Get following-up phases by component ID", description = "Retrieve all following-up phases associated with a specific component.")
    @ApiResponse(responseCode = "200", description = "Successful response",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = FollowingUp.class))))
    @GetMapping("/by-component-id/{id}")
    public ResponseEntity<Flux<FollowingUp>> getByComponentId(
            @Parameter(description = "ID of the component", required = true)
            @PathVariable String id) {
        return ResponseEntity.ok(followingUpService.getByComponentId(id));
    }

    @Operation(summary = "Save a following-up phase", description = "Create and save a new following-up phase in the system.")
    @ApiResponse(responseCode = "201", description = "Following-up phase saved successfully",
            content = @Content(schema = @Schema(implementation = FollowingUp.class)))
    @PostMapping
    public Mono<ResponseEntity<MessageResponse>> save(
            @Parameter(description = "Details of the following-up phase to be saved", required = true)
            @RequestBody FollowingUp followingUp) {
        return followingUpService.save(followingUp)
                .then(Mono.fromCallable(() -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(new MessageResponse("Following-up phase saved successfully"))));
    }

//    @Operation(summary = "Get all Following Up Object", description = "Retrieve all Following Up Object.")
//    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FollowingUpObject.class))))
//    @GetMapping("/following-up-object")
//    public ResponseEntity<Flux<FollowingUpObject>> getFollowingUpObject() {
//        return ResponseEntity.ok(followingUpService.getFollowingUpObject());
//    }

//    @Operation(summary = "Get all Observation", description = "Retrieve all Observation.")
//    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Observation.class))))
//    @GetMapping("/observation")
//    public ResponseEntity<Flux<Observation>> getObservation() {
//        return ResponseEntity.ok(followingUpService.getObservation());
//    }

//    @Operation(summary = "Get all Recommendation", description = "Retrieve all Recommendation.")
//    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Recommendation.class))))
//    @GetMapping("/recommendation")
//    public ResponseEntity<Flux<Recommendation>> getRecommendation() {
//        return ResponseEntity.ok(followingUpService.getRecommendation());
//    }

    @Operation(summary = "Save a sortie phase", description = "Create and save a new sortie in the system.")
    @ApiResponse(responseCode = "201", description = "sortie saved successfully",
            content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    @PostMapping("/sortie")
    public Mono<ResponseEntity<MessageResponse>> save(
            @Parameter(description = "Details of the Sortie to be saved", required = true)
            @RequestBody Sortie sortie) {
        return followingUpService.saveSortie(sortie)
                .then(Mono.fromCallable(() -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(new MessageResponse("Sortie saved successfully"))));
    }
    @Operation(summary = "Save a sortie for Architect And BET", description = "Create and save a new sortie Architect And BET in the system.")
    @ApiResponse(responseCode = "201", description = "sortie saved successfully",
            content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    @PostMapping("/sortie-entreprise")
    public Mono<Void>  saveSortie(
            @Parameter(description = "Details of the Sortie to be saved", required = true)
            @RequestBody Sortie sortie) {
        return followingUpService.sendSortieToService(sortie);
    }

    @Operation(summary = "Delete a sortie by ID", description = "Delete a sortie from the system using its ID.")
    @ApiResponse(responseCode = "200", description = "Sortie deleted successfully",
            content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    @ApiResponse(responseCode = "404", description = "Sortie not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @DeleteMapping("/sortie/{id}")
    public Mono<ResponseEntity<MessageResponse>> deleteById(
            @Parameter(description = "ID of the Sortie to be deleted", required = true)
            @PathVariable String id) {
        return followingUpService.deleteSortieById(id)
                .then(Mono.fromCallable(() -> ResponseEntity.ok(new MessageResponse("Sortie deleted successfully"))))
                .onErrorResume(ApiException.class, e -> Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Sortie not found: " + e.getMessage()))));
    }

    @GetMapping("/sortie")
    @Operation(summary = "Get all sorties with technician and lot details", description = "Get a list of all sorties, including technician and lot details.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = SortieWithTechnicianAndLot.class)))
    public ResponseEntity<Flux<SortieWithTechnicianAndLot>> getSortiesWithDetails() {
        return ResponseEntity.ok(followingUpService.getAllSortiesWithDetails());
    }

    @Operation(summary = "Get sortie by technician ID ", description = "Get all sortie associated.")
    @ApiResponse(responseCode = "200", description = "Successful response",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Sortie.class))))
    @GetMapping("/sortie/find-sorties-by-technician-id/{userId}")
    public ResponseEntity<Flux<SortieDto>> getSortieByTechnicianId(
            @Parameter(description = "userId for technician", required = true)
            @PathVariable String userId) {
        return ResponseEntity.ok(followingUpService.getSortieByTechnicianId(userId));
    }

    @Operation(summary = "Get sortie by technician ID ", description = "Get all sortie associated.")
    @ApiResponse(responseCode = "200", description = "Successful response",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Sortie.class))))
    @GetMapping("/sortie/find-sorties-by-technician-id-true/{userId}")
    public ResponseEntity<Flux<SortieDto>> getSortieTrueByTechnicianId(
            @Parameter(description = "userId", required = true)
            @PathVariable String userId) {
        return ResponseEntity.ok(followingUpService.getSortieTrueByTechnicianId(userId));
    }

    @Operation(summary = "Get Lot by technician ID", description = "Retrieve all lot associated.")
    @ApiResponse(responseCode = "200", description = "Successful response",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = LotDto.class))))
    @GetMapping("/find-lot-by-user-id/{userId}")
    public ResponseEntity<Flux<LotDto>> getLotByUserId(
            @Parameter(description = "ID of the user", required = true)
            @PathVariable String userId) {
        return ResponseEntity.ok(followingUpService.getLotByUserId(userId));
    }

    @Operation(summary = "Get Lot by technician ID", description = "Retrieve all lot associated.")
    @ApiResponse(responseCode = "200", description = "Successful response",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = LotDto.class))))
    @GetMapping("/find-lot-by-technician-id/{technicianId}")
    public ResponseEntity<Flux<LotDto>> getLotByTechnicianId(
            @Parameter(description = "ID of the technician", required = true)
            @PathVariable String technicianId) {
        return ResponseEntity.ok(followingUpService.getLotByTechnicianId(technicianId));
    }

    @Operation(summary = "Get following-up phases by lot ID", description = "Retrieve all following-up phases associated with a specific component.")
    @ApiResponse(responseCode = "200", description = "Successful response",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = FollowingUp.class))))
    @GetMapping("/by-lot-id/{id}")
    public ResponseEntity<Mono<FollowingUp>> getByLotId(
            @Parameter(description = "ID of the component", required = true)
            @PathVariable String id) {
        return ResponseEntity.ok(followingUpService.getByLotId(id));
    }

    @GetMapping("/motif")
    @Operation(summary = "Get all motifs", description = "Get a list of all motifs in the system.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Motif.class)))
    public ResponseEntity<Flux<Motif>> getMotifs() {
        return ResponseEntity.ok(followingUpService.getMotifs());
    }

    @Operation(summary = "Save a motif", description = "Create and save a new motif.")
    @ApiResponse(responseCode = "201", description = "motif saved successfully", content = @Content(schema = @Schema(implementation = Motif.class)))
    @PostMapping("/motif")
    public Mono<ResponseEntity<Motif>> save(@RequestBody Motif motif) {
        return followingUpService.save(motif).map(savedMotif -> ResponseEntity.status(HttpStatus.CREATED).body(savedMotif));
    }


    @Operation(summary = "Get sortie by lot ID", description = "Get sortie by lot ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Sortie.class)))
    @GetMapping("/get-last-sortie-by-lot-id/{id}")
    public Mono<SortieWithPriceSchedule> getLastSortieByLotIdV2(
            @Parameter(description = "ID of the lot", required = true)
            @PathVariable String id) {
        return followingUpService.getLastSortieByLotIdV2(id);
    }

    @Operation(summary = "Get sortie by lot ID", description = "Get sortie by lot ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = SortieDto.class)))
    @GetMapping("/get-last-sortie-by-lot-id-v3/{LotId}")
    public Flux<SortieDto> getSortieByLotIdV3(
            @Parameter(description = "ID of the lot", required = true)
            @PathVariable String LotId) {
        return followingUpService.getSortieByLotIdV3(LotId);
    }


    @Operation(summary = "Get following up phase File by component ID", description = "Retrieve a following up phase File by component ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = FollowingUpFile.class)))
    @GetMapping("/get-file-following-up/{id}")
    public Mono<FollowingUpFile> getFileFollowingUp(
            @Parameter(description = "ID of the component", required = true)
            @PathVariable String id) {
        return followingUpService.getFileFollowingUp(id);
    }


    @Operation(summary = "Get all Status Order Service", description = "Retrieve all Status Order Service.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = StatusOrderService.class))))
    @GetMapping("/Status-Order-Service")
    public ResponseEntity<Flux<StatusOrderService>> getStatusOrderService() {
        return ResponseEntity.ok(followingUpService.getStatusOrderService());
    }

    @Operation(summary = "Save a Status Order Service", description = "Create and save a new Status Order Service.")
    @ApiResponse(responseCode = "201", description = "Trigger element saved successfully", content = @Content(schema = @Schema(implementation = StatusOrderService.class)))
    @PostMapping("/Status-Order-Service")
    public Mono<ResponseEntity<StatusOrderService>> saveStatusOrderService(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Status Order Service details", required = true)
            @RequestBody StatusOrderService statusOrderService) {
        return followingUpService.saveStatusOrderService(statusOrderService)
                .map(savedStatusOrderService -> ResponseEntity.status(HttpStatus.CREATED).body(savedStatusOrderService));
    }

    @GetMapping("/person/{userId}")
    public Mono<Person> getPerson(@PathVariable String userId) {
        return followingUpService.getPersonByIdUser(userId);
    }

    @GetMapping("/file-lot/{idLot}")
    public Mono<List<SortieResponse>> getFileSortie(@PathVariable String idLot) {
        return followingUpService.getFileSortie(idLot);
    }

    @GetMapping("/last-phase/{componentID}")
    public Mono<String> getLastPhaseByComponentId(@PathVariable String componentID) {
        return followingUpService.getLastPhaseByComponentId(componentID);
    }


    @Operation(summary = "Get sortie by lot ID", description = "Get sortie by lot ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = SortieDto.class)))
    @GetMapping("/get-all-sortie-by-lot-id")
    public Mono<PageSupport<SortieDto>> getAllSortieByLot(@RequestParam(value = "lotId", required = false) String lotId,
                                                          @RequestParam(value = "visitType", required = false) List<VisitType> visitType,
                                                          @Parameter(description = "Page number for pagination", example = "0")
                                                          @RequestParam(name = "page", defaultValue = "0") int page,
                                                          @Parameter(description = "Page size for pagination", example = "10")
                                                          @RequestParam(name = "size", defaultValue = "10") int size) {
        return followingUpService.getAllSortieByLot(lotId, visitType, page, size);
    }


    @Operation(summary = "Get all sortie by technician ID", description = "Get all sortie by technician ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = SortieDto.class)))
    @GetMapping("/get-all-sortie-by-technician-id")
    public Mono<PageSupport<SortieWithTechnicianAndLot>> getAllSortieByLotAndTechnicianId(@RequestParam(value = "technicianId", required = false) String technicianId,
                                                                                          @Parameter(description = "Page number for pagination", example = "0")
                                                                                          @RequestParam(name = "page", defaultValue = "0") int page,
                                                                                          @Parameter(description = "Page size for pagination", example = "10")
                                                                                          @RequestParam(name = "size", defaultValue = "10") int size) {
        return followingUpService.getAllSortieByLotandTechnicienId(technicianId, page, size);
    }


    @GetMapping("/last-phase-by-lot/{lotId}")
    public Mono<String> getLastPhaseByLotId(@PathVariable String lotId) {
        return followingUpService.getLastPhaseBylotId(lotId);
    }

    @GetMapping("/last-phase-by-lot-V2/{lotId}")
    public Mono<PhaseResponse> getLastPhaseByLotIdV2(@PathVariable String lotId) {
        return followingUpService.getLastPhaseBylotIdV2(lotId);
    }

    @GetMapping("/Info-compte/{userId}")
    public Mono<InfoCompte> getInfoCompte(@PathVariable String userId) {
        return followingUpService.getInfoCompte(userId);
    }

    @GetMapping("/recommendation/{userId}/{lotId}")
    public Flux<Recommendation> getRecommendationWithUserRole(@PathVariable String userId, @PathVariable String lotId) {
        return followingUpService.getRecommendationWithUserRole(userId, lotId);
    }

    @GetMapping("/recommendation")
    public Flux<Recommendation> getRecommendation() {
        return followingUpService.getRecommendation();
    }

    @Operation(summary = "Get all Following Up Object", description = "Retrieve all Following Up Object.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FollowingUpObject.class))))
    @GetMapping("/following-up-object/{userId}/{lotId}")
    public ResponseEntity<Flux<FollowingUpObject>> getFollowingUpObject(@PathVariable String userId, @PathVariable String lotId) {
        return ResponseEntity.ok(followingUpService.getFollowingUpObjectwithRole(userId, lotId));
    }

    @Operation(summary = "Get all Following Up Object", description = "Retrieve all Following Up Object.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FollowingUpObject.class))))
    @GetMapping("/following-up-object")
    public ResponseEntity<Flux<FollowingUpObject>> getFollowingUpObject() {
        return ResponseEntity.ok(followingUpService.getFollowingUpObject());
    }


    @Operation(summary = "Get all Observation", description = "Retrieve all Observation.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Observation.class))))
    @GetMapping("/observation")
    public ResponseEntity<Flux<Observation>> getObservation() {
        return ResponseEntity.ok(followingUpService.getObservation());
    }

    @Operation(summary = "Get all Observation", description = "Retrieve all Observation.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Observation.class))))
    @GetMapping("/observation/{userId}/{lotId}")
    public ResponseEntity<Flux<Observation>> getObservationwithRol(@PathVariable String userId, @PathVariable String lotId) {
        return ResponseEntity.ok(followingUpService.getObservationwithRole(userId, lotId));
    }

    @GetMapping("get-lot/{idUser}/{type}")
    public Mono<PageSupport<LotDto>> getLotsByUserId(
            @PathVariable String idUser, @PathVariable String type,
            @Parameter(description = "Page number for pagination", example = "0")
            @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size for pagination", example = "10")
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return followingUpService.getLotsByUserId(idUser, type, page, size);

 
    }
    
/* 
   @GetMapping("get-lot/{idUser}/{type}")
    public int getMobile() {

        return 0;
            } */
            

    @PutMapping("/update-sortie/{IdSortie}")
    public Mono<Void> updateSortie(
            @PathVariable String IdSortie,
            @RequestParam(value = "validatedByArchitect", required = false) EtatSortie validatedByArchitect,@RequestParam(value = "validatedByBet", required = false) EtatSortie validatedByBet) {
        return followingUpService.updatesortie(IdSortie,validatedByArchitect,validatedByBet);

    }
    @GetMapping("/enterprise/{Id}")

    public Mono<Enterprise> getEntrepriseById(
            @PathVariable String Id){
        return followingUpService.getEntrepriseById(Id);

    }


    @Operation(summary = "Count validated sorties by lot ID", description = "Get the count of validated sorties for a specific lot.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Long.class)))
    @GetMapping("/count-sortie-validate/{Id}")
    public Mono<Long> getNumberSortieValide(
            @Parameter(description = "ID of the lot", required = true)
            @PathVariable String Id) {
        return followingUpService.countValidatedSortiesByLotId(Id);
    }

    // ADD THIS NEW ENDPOINT:
    @Operation(summary = "Get unvalidated sorties (Robust)", description = "Get unvalidated sorties, handling missing lots gracefully.")
    @GetMapping("/sortie/find-sorties-by-technician-id-false/{userId}")
    public ResponseEntity<Flux<SortieDto>> getSortieFalseByTechnicianId(
            @Parameter(description = "userId", required = true)
            @PathVariable String userId) {
        return ResponseEntity.ok(followingUpService.getSortieFalseByTechnicianId(userId));
    }



}
