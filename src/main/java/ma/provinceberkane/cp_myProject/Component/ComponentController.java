package ma.provinceberkane.cp_myProject.Component;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.*;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/cp-my-project/components")
@RequiredArgsConstructor
@Tag(name = "Component Management", description = "APIs for managing components and related entities")
public class ComponentController {

    private final ComponentService componentService;

    @GetMapping
    @Operation(summary = "Fetch all components", description = "Retrieve a list of all components in the system.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Component.class)))
    public ResponseEntity<Flux<Component>> getComponents() {
        return ResponseEntity.ok(componentService.getAll());
    }

    @PostMapping
    @Operation(summary = "Save a component", description = "create or update a component.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Component.class)))
    public Mono<ResponseEntity<Component>> saveOrUpdateComponent(@RequestBody Component component) {
        return componentService.saveOrUpdateComponent(component)
                .map(savedComponent -> ResponseEntity.status(HttpStatus.CREATED).body(savedComponent));
    }

    @GetMapping("/by-planning-id/{id}")
    @Operation(summary = "Get components by planning ID", description = "Retrieve a list of components associated with a specific planning ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Component.class)))
    public Flux<Component> getComponentsByPlanningId(@PathVariable String id) {
        return componentService.getByPlanningId(id);
    }

    @GetMapping("/by-id/{id}")
    @Operation(summary = "Get a component by ID", description = "Retrieve a specific component by its unique ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Component.class)))
    public Mono<Component> getComponentById(@PathVariable String id) {
        return componentService.getById(id);
    }

    @GetMapping("/regions")
    @Operation(summary = "Fetch all regions", description = "Retrieve a list of all regions.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = String.class)))
    public Flux<String> getRegions() {
        return componentService.getRegions();
    }

    @GetMapping("/provinces")
    @Operation(summary = "Fetch provinces by region", description = "Retrieve a list of provinces filtered by the given region (optional).")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Province.class)))
    public Flux<Province> getProvincesByRegion(@RequestParam(value = "region", required = false) String region) {
        return componentService.getProvinces(region);
    }

    @GetMapping("/communes-by-province-id/{id}")
    @Operation(summary = "Fetch communes by province ID", description = "Retrieve a list of communes associated with a specific province ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Commune.class)))
    public Flux<Commune> getCommunesByProvinceId(@PathVariable String id) {
        return componentService.getCommunesByProvinceId(id);
    }

    @Operation(summary = "Get all planning phases", description = "Retrieve all planning phases with optional filtering by idea and pagination.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Object.class)))
    @GetMapping("/by-name")
    public Mono<PageSupport<ComponentDto>> getAll(
            @Parameter(description = "Filter by name")
            @RequestParam(name =
                    "name", required = false) String name,
            @Parameter(description = "Page number for pagination", example = "0")
            @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size for pagination", example = "10")
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return componentService.getAll(name, page, size);
    }

    @Operation(summary = "Get all components with their lots and phase information", 
               description = "Retrieve all components (marchés) with associated lots, phase status, and user info. Used for Liste des Marchés page.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Object.class)))
    @GetMapping("/with-lots")
    public Mono<PageSupport<ComponentWithLotsDto>> getAllComponentsWithLots(
            @Parameter(description = "Filter by name")
            @RequestParam(name = "name", required = false) String name,
            @Parameter(description = "Page number for pagination", example = "0")
            @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size for pagination", example = "10")
            @RequestParam(name = "size", defaultValue = "10") int size,
            @Parameter(description = "Filter by sector ID")
            @RequestParam(name = "sectorId", required = false) String sectorId,
            @Parameter(description = "Filter by region name")
            @RequestParam(name = "regionName", required = false) String regionName,
            @Parameter(description = "Filter by commune name")
            @RequestParam(name = "communeName", required = false) String communeName,
            @Parameter(description = "Filter by year")
            @RequestParam(name = "year", required = false) Integer year,
            @Parameter(description = "Filter by program ID")
            @RequestParam(name = "programId", required = false) String programId,
            @Parameter(description = "Filter by partner ID")
            @RequestParam(name = "partnerId", required = false) String partnerId,
            @Parameter(description = "Filter by project manager ID")
            @RequestParam(name = "projectManagerId", required = false) String projectManagerId,
            @Parameter(description = "MOA or MOD type filter")
            @RequestParam(name = "moaModType", required = false) String moaModType) {
        return componentService.getAllComponentsWithLots(name, page, size, sectorId, regionName, 
                communeName, year, programId, partnerId, projectManagerId, moaModType);
    }

    @GetMapping("/etat-marche-by-component-id/{id}")
    @Operation(summary = "Get an etat marche by component ID", description = "Retrieve a specific component by its unique ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = EtatMarche.class)))
    public Mono<EtatMarche> getEtatMarcheByComponentId(@PathVariable String id) {
        return componentService.getEtatMarcheByComponentId(id);
    }


    @PostMapping("save-etat-marche")
    @Operation(summary = "Save an etat marche", description = "create or update an etat marche.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = EtatMarche.class)))
    public Mono<ResponseEntity<EtatMarche>> saveEtatMarche(@RequestBody EtatMarche etatMarche) {
        return componentService.saveEtatMarche(etatMarche)
                .map(savedEtatMarche -> ResponseEntity.status(HttpStatus.CREATED).body(savedEtatMarche));
    }
}
