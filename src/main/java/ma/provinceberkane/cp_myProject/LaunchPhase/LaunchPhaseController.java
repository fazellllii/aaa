package ma.provinceberkane.cp_myProject.LaunchPhase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.MessageResponse;
import ma.provinceberkane.cp_myProject._dto.filePayload.LaunchFile;
import ma.provinceberkane.cp_myProject._dto.launchPhase.Launching;
import ma.provinceberkane.cp_myProject._dto.launchPhase.LaunchingDto;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.ResponseLot;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.PriceSchedule;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/cp-my-project/launch-phases")
@RequiredArgsConstructor
public class LaunchPhaseController {
    private final LaunchPhaseService launchPhaseService;

    @PostMapping
    public Mono<ResponseEntity<Launching>> save(@RequestBody LaunchingDto launching) {
        return launchPhaseService.saveLaunching(launching)
                .map(savedLaunching -> ResponseEntity.status(HttpStatus.CREATED).body(savedLaunching));
    }

    @PostMapping("/save-price-schedule")
    public Mono<PriceSchedule> priceScheduleSave(@RequestBody PriceSchedule priceSchedule) {
        return launchPhaseService.priceScheduleSave(priceSchedule);
    }

    @PostMapping("/save-lot")
    public Mono<ResponseEntity<Lot>> saveLot(@RequestBody Lot lot) {
        return launchPhaseService.lotSave(lot)
                .map(savedLot -> ResponseEntity.status(HttpStatus.CREATED).body(savedLot));
    }

    @Operation(summary = "Get Launching phases by component ID", description = "Retrieve all Launching phases associated with a specific component.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Launching.class))))
    @GetMapping("/by-component-id/{id}")
    public ResponseEntity<Mono<LaunchingDto>> getByComponentId(
            @Parameter(description = "ID of the component", required = true) @PathVariable String id) {
        return ResponseEntity.ok(launchPhaseService.getByComponentId(id));

    }

    @Operation(summary = "Get lot  by component ID", description = "Retrieve all lot associated with a specific component.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Lot.class))))
    @GetMapping("/get-lot-by-component-id/{id}")
    public ResponseEntity<Flux<Lot>> getLotByComponentId(
            @Parameter(description = "ID of the component", required = true) @PathVariable String id) {
        return ResponseEntity.ok(launchPhaseService.getLotByIdCompenent(id));

    }

    @Operation(summary = "Get launching phase File by component ID", description = "Retrieve a launching phase File by component ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = LaunchFile.class)))
    @GetMapping("/get-file-launching/{id}")
    public Flux<LaunchFile> getFileLaunching(
            @Parameter(description = "ID of the component", required = true) @PathVariable String id) {
        return launchPhaseService.getFileLaunching(id);
    }

    @Operation(summary = "Get a price schedule by lot ID", description = "Retrieve a price schedule by lot ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = PriceSchedule.class)))
    @GetMapping("/price-schedules-by-lotId/{idLot}")
    public Flux<PriceSchedule> getPriceSchedules(@PathVariable String idLot) {
        return launchPhaseService.getAllPriceSchedule(idLot);
    }

    @Operation(summary = "Delete a price and lot by ID", description = "Delete a price from the system using its ID.")
    @ApiResponse(responseCode = "200", description = "price and lot deleted successfully", content = @Content(schema = @Schema(implementation = MessageResponse.class)))

    @DeleteMapping("/delete-lot/{id}")
    public Mono<Void> deletePriceAndLotById(
            @Parameter(description = "ID of the lot to be deleted", required = true) @PathVariable String id) {
        return launchPhaseService.deletePriceAndLotById(id);
    }

    @Operation(summary = "Get all planning phases", description = "Retrieve all planning phases with optional filtering by idea and pagination.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Object.class)))
    @GetMapping("/lot/by-name")
    public Mono<PageSupport<ResponseLot>> getAllByName(
            @Parameter(description = "Filter by name") @RequestParam(name = "name", required = false) String name,
            @Parameter(description = "Page number for pagination", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size for pagination", example = "10") @RequestParam(name = "size", defaultValue = "10") int size) {
        return launchPhaseService.getAllByName(name, page, size);
    }

    @Operation(summary = "Get lots by Ordre de Service status", description = "Retrieve all lots where the latest OS has the specified status.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(array = @ArraySchema(schema = @Schema(implementation = Lot.class))))
    @GetMapping("/lots/by-os-status/{status}")
    public Flux<Lot> getLotsByOsStatus(@PathVariable String status) {
        return launchPhaseService.getLotsByOsStatus(status);
    }

    @Operation(summary = "Get delay status for all lots", description = "Returns each lot with calculated delay and status (EN_RETARD, EN_RISQUE_DE_RETARD, A_L_HEURE)")
    @ApiResponse(responseCode = "200", description = "Successful response")
    @GetMapping("/lots/delay-status")
    public Flux<LotDelayStatusDTO> getDelayStatus() {
        return launchPhaseService.getDelayStatus();
    }
}
