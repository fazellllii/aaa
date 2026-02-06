package ma.provinceberkane.cp_myProject.Reunion;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._dto.reunion.Meeting;
import ma.provinceberkane.cp_myProject._dto.reunion.Reunion;
import ma.provinceberkane.cp_myProject._dto.reunion.support.*;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/cp-my-project")
@RequiredArgsConstructor
@Tag(name = "Reunion", description = "API for managing reunion.")

public class ReunionController {
    private final ReunionService reunionService;
    @Operation(summary = "Get all meeting", description = "Get a list of all meeting.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Meeting.class)))
    @GetMapping("/get-meeting")
    public ResponseEntity<Flux<Meeting>> getMeeting() {
        try {
            return ResponseEntity.ok(reunionService.getMeeting());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Flux.error(e));
        }
    }
    @Operation(summary = "Save a new meeting", description = "Creates a new meeting.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Meeting.class)))
    @PostMapping("/save-meeting")
    public Mono<ResponseEntity<Meeting>> MeetingSave(@RequestBody Meeting meeting) {

        return reunionService.save(meeting)
                .map(savedMeeting -> ResponseEntity.status(HttpStatus.CREATED).body(savedMeeting));
    }
    @GetMapping("/get-reunion-by-month-and-year")
    public ResponseEntity<Flux<Reunion>> getReunion(@RequestParam(value = "month", required = false) Integer month, @RequestParam(value = "year", required = false) Integer year) {
        return ResponseEntity.ok(reunionService.getReunion(month,year  ));
    }

    @Operation(summary = "Get all instruction", description = "Get a list of all instruction.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = MeetingInstruction.class)))
    @GetMapping("/get-instruction")
    public ResponseEntity<Flux<MeetingInstruction>> getInstruction() {
        try {
            return ResponseEntity.ok(reunionService.getInstruction());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Flux.error(e));
        }
    }



    @Operation(summary = "Save instruction", description = "Create and save a new instruction.")
    @ApiResponse(responseCode = "201", description = "motif saved successfully", content = @Content(schema = @Schema(implementation = MeetingInstruction.class)))
    @PostMapping("/instruction")
    public Mono<ResponseEntity<MeetingInstruction>> save(@RequestBody MeetingInstruction motif) {
        return reunionService.saveMeetingInstruction(motif).map(savedMotif -> ResponseEntity.status(HttpStatus.CREATED).body(savedMotif));
    }
    @GetMapping("/get-lot-instriction/{idTec}")
    public Flux<MeetingDto> getInstructionsByTechnicianId(@PathVariable String idTec) {
        return reunionService.getInstructionsByTechnicianId(idTec);
    }
    @Operation(summary = "update a new status", description = "update a new status.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Meeting.class)))
    @PutMapping("/update-meeting-status/{meetingId}")
    public Mono<Void> MeetingSave(@PathVariable String meetingId,@RequestBody Status status) {

        return reunionService.updateStatus(meetingId,status);

    }

    @GetMapping("/meeting-by-id/{id}")
    public Flux<MeetingDto> getById(
            @Parameter(description = "ID of the meeting", required = true)
            @PathVariable Integer id) {
        return reunionService.getById(id);
    }
 @DeleteMapping("delete-meeting-by-id/{id}")
    public Mono<Void> deleteById(
            @Parameter(description = "ID of the meeting", required = true)
            @PathVariable String id){
        return reunionService.deleteById(id);
    }
    @GetMapping("/meeting-by-instruction-id-or-meeting-date")
    public Flux<MeetingDto> getByInstructionIdOrMeetingDate(@RequestParam(required = false) String instructionId,
                                               @RequestParam(required = false) String meetingDate) {
        return reunionService.getByInstructionIdOrMeetingDate(instructionId, meetingDate);
    }

    @GetMapping("/meeting-by-instruction-id-and-meeting-date")
    public Flux<MeetingDto> getByInstructionIdAndMeetingDate(@RequestParam(required = true) String instructionId,
                                               @RequestParam(required = true) String meetingDate) {
        return reunionService.getByInstructionIdAndMeetingDate(instructionId, meetingDate);
    }



    @Operation(summary = "update a new description", description = "update a new description.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Meeting.class)))
    @PutMapping("/update-meeting-description/{meetingId}")
    public Mono<Void> MeetingDescription(@PathVariable String meetingId, @RequestBody String description) {

        return reunionService.MeetingDescription(meetingId,description);

    }
    @GetMapping("/meeting-date")
    public Flux<String> getDate() {
        return reunionService.getDate();
    }


    @Operation(summary = "Save a new Governor Instruction", description = "Creates a new Governor Instruction.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = GovernorInstruction.class)))
    @PostMapping("/save-governor-instruction")
    public Mono<ResponseEntity<GovernorInstruction>> saveGovernorInstruction(@RequestBody GovernorInstruction governorInstruction) {
        return reunionService.saveGovernorInstruction(governorInstruction)
                .map(savedGovernorInstruction -> ResponseEntity.status(HttpStatus.CREATED).body(savedGovernorInstruction));
    }

    @Operation(summary = "Get planning phase by ID", description = "Retrieve a planning phase by its unique ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = GovernorInstruction.class)))
    @GetMapping("get-governor-instruction-by-planning/{id}")
    public Mono<PageSupport<GovernorInstruction>> getGovernorInstructionByPlanningId(
            @PathVariable String id,
            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){
        return reunionService.getGovernorInstructionByPlanningId(id , page, size);
    }

    @Operation(summary = "Get planning phase by ID and empty action", description = "Retrieve a planning phase by its unique ID.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = GovernorInstruction.class)))
    @GetMapping("get-governor-instruction-by-empty-action")
    public Mono<PageSupport<GovernorInstruction>> getGovernorInstructionByPlanningIdAndEmptyAction(
            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){
        return reunionService.getGovernorInstructionByPlanningIdAndEmptyAction(  page, size);
    }

    @DeleteMapping("delete-governor-instruction-by-id/{id}")
    public Mono<Void> deleteGouvernorInstructionById(
            @Parameter(description = "ID of the governor instruction", required = true)
            @PathVariable String id) {
        return reunionService.deleteGouvernorInstructionById(id);
    }

    @GetMapping("get-governor-instruction-by-lot-id/{id}")
    public Flux<GovernorInstruction> getGovernorInstructionByLotId(
            @Parameter(description = "ID of the lot", required = true)
            @PathVariable String id) {
        return reunionService.getGovernorInstructionByLotId(id);
    }

    @GetMapping("/get-reserved-suite-status")
    public Flux<ReservedSuiteStatus> getReservedSuiteStatus() {
        return reunionService.getReservedSuiteStatus();
    }

    @Operation(summary = "Save a new reserved suite status", description = "Creates a new reserved suite status.")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = ReservedSuiteStatus.class)))
    @PostMapping("/save-reserved-suite-status")
    public Mono<ResponseEntity<ReservedSuiteStatus>> saveReservedSuiteStatus(@RequestBody ReservedSuiteStatus reservedSuiteStatus) {
        return reunionService.saveReservedSuiteStatus(reservedSuiteStatus)
                .map(savedReservedSuiteStatus -> ResponseEntity.status(HttpStatus.CREATED).body(savedReservedSuiteStatus));
    }

    @GetMapping("get-governor-instruction-by-Entreprise-id/{EntrepriseId}")
    public Mono<PageSupport<GovernorInstructionDto>> getGovernorInstructionByEntrepriseId(
            @Parameter(description = "ID of the lot", required = true)
            @PathVariable String EntrepriseId,
            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size) {
        return reunionService.getGovernorInstructionByEntrepriseId(EntrepriseId, page,size );
    }



    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = GovernorInstruction.class)))
    @GetMapping("get-governor-instruction")
    public Mono<PageSupport<GovernorInstructionwithplaningDto>> getGovernorInstruction(
            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){
        return reunionService.getGovernorInstruction(page, size);
    }



    @GetMapping("/get-governor-instriction-for-technician/{idTec}")
    public Flux<GovernorInstructionDto> getGovernorInstructionsByTechnicianId(@PathVariable String idTec) {
        return reunionService.getGovernorInstructionsByTechnicianId(idTec);
    }

    @GetMapping("get-lot-by-id-v2/{id}")
    public Mono<Lot> getLotById(
            @PathVariable String id) {
        return reunionService.getLotByIdV2(id);
    }

    @GetMapping("/get-case-destinataire-by-lot-id/{id}")
    public Mono<CaseDestinataireDTO> getCaseDestinataireByLotId(@PathVariable String id) {
        return reunionService.getCaseDestinataireByLotId(id);
    }

    @GetMapping("get-governor-instruction-by-empty-action-and-enterprise-id")
    public Mono<PageSupport<GovernorInstruction>> getGovernorInstructionByEmptyActionAndEnterpriseId(
            @RequestParam(value = "enterpriseId") String enterpriseId,
            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){
        return reunionService.getGovernorInstructionByEmptyActionAndEnterpriseId(enterpriseId,page, size);
    }

    @PutMapping("/update-get-governor-instruction")
    public Mono<Void> updateGovernorInstruction(
            @RequestParam String enterpriseId,
            @RequestParam String governorInstructionId) {
        return reunionService.updateGovernorInstruction(enterpriseId, governorInstructionId);
    }

    // ============================================================================
    // MARCHÉ-BASED ENDPOINTS
    // ============================================================================

    @Operation(summary = "Get all distinct Marché numbers", description = "Get all unique Marché numbers in the system for dropdown population.")
    @ApiResponse(responseCode = "200", description = "Successful response")
    @GetMapping("/distinct-marche-numbers")
    public ResponseEntity<Flux<String>> getDistinctMarcheNumbers() {
        return ResponseEntity.ok(reunionService.getDistinctMarcheNumbers());
    }

    @Operation(summary = "Get lots by Marché number", description = "Get all lots belonging to a specific Marché.")
    @ApiResponse(responseCode = "200", description = "Successful response")
    @GetMapping("/lots-by-marche")
    public ResponseEntity<Flux<Lot>> getLotsByMarcheNumber(
            @Parameter(description = "The Marché number to search for")
            @RequestParam("marcheNumber") String marcheNumber) {
        return ResponseEntity.ok(reunionService.getLotsByMarcheNumber(marcheNumber));
    }

    // ============================================================================
    // MOA INSTRUCTION READ STATUS ENDPOINTS
    // ============================================================================

    @Operation(summary = "Get unread instructions for MOA", description = "Get instructions that have not been read by MOA users (moaReadAt is null).")
    @ApiResponse(responseCode = "200", description = "Successful response")
    @GetMapping("/get-unread-instructions-moa")
    public Mono<PageSupport<GovernorInstruction>> getUnreadInstructionsMoa(
            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size) {
        return reunionService.getUnreadInstructionsByMoa(page, size);
    }

    @Operation(summary = "Mark instruction as read by MOA", description = "Sets the moaReadAt timestamp on the instruction.")
    @ApiResponse(responseCode = "200", description = "Instruction marked as read")
    @PutMapping("/mark-instruction-read-moa/{instructionId}")
    public Mono<Void> markInstructionReadByMoa(
            @Parameter(description = "The instruction ID to mark as read")
            @PathVariable String instructionId) {
        return reunionService.markInstructionReadByMoa(instructionId);
    }

    // ============================================================================
    // MARCHÉ INSTRUCTION CREATION ENDPOINT
    // ============================================================================

    @Operation(summary = "Create instruction for a Marché", 
               description = "Creates an instruction for a Marché and propagates it to all its Lots. " +
                             "This automatically creates instruction records for each lot and notifies all associated enterprises.")
    @ApiResponse(responseCode = "200", description = "Instruction created successfully")
    @PostMapping("/create-instruction-for-marche")
    public Mono<ma.provinceberkane.cp_myProject._dto.reunion.MarcheInstructionResponse> createInstructionForMarche(
            @RequestBody ma.provinceberkane.cp_myProject._dto.reunion.MarcheInstructionRequest request) {
        return reunionService.createInstructionForMarche(request);
    }

    // ============================================================================
    // INSTRUCTION RESPONSE ENDPOINTS (Proxy to my_project_reunion service)
    // ============================================================================

    @Operation(summary = "Save instruction response", 
               description = "Save a response to an instruction (Enterprise view - filtered by enterprise)")
    @ApiResponse(responseCode = "201", description = "Response saved successfully")
    @PostMapping("/save-instruction-response")
    public Mono<ResponseEntity<Object>> saveInstructionResponse(
            @RequestBody Object response,
            @RequestHeader("X-Enterprise-Id") String enterpriseId) {
        return reunionService.saveInstructionResponse(response, enterpriseId)
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved));
    }

    @Operation(summary = "Get instruction responses", 
               description = "Get responses for a specific instruction (Enterprise view - filtered by enterprise)")
    @ApiResponse(responseCode = "200", description = "Successful response")
    @GetMapping("/get-instruction-responses/{instructionId}")
    public ResponseEntity<Flux<Object>> getInstructionResponses(
            @PathVariable String instructionId,
            @RequestHeader("X-Enterprise-Id") String enterpriseId) {
        return ResponseEntity.ok(reunionService.getInstructionResponses(instructionId, enterpriseId));
    }

    @Operation(summary = "Get all instruction responses", 
               description = "Get ALL responses for a specific instruction (Admin/TopManager view - no enterprise filter)")
    @ApiResponse(responseCode = "200", description = "Successful response")
    @GetMapping("/get-all-instruction-responses/{instructionId}")
    public ResponseEntity<Flux<Object>> getAllInstructionResponses(
            @PathVariable String instructionId) {
        return ResponseEntity.ok(reunionService.getAllInstructionResponses(instructionId));
    }

    @Operation(summary = "Save instruction response as Admin", 
               description = "Save a response to an instruction as Admin/Top Manager (bypasses enterprise authorization)")
    @ApiResponse(responseCode = "201", description = "Response saved successfully")
    @PostMapping("/save-instruction-response-admin")
    public Mono<ResponseEntity<Object>> saveInstructionResponseAsAdmin(
            @RequestBody Object response,
            @RequestHeader(value = "X-Enterprise-Name", defaultValue = "Top Manager") String enterpriseName) {
        return reunionService.saveInstructionResponseAsAdmin(response, enterpriseName)
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved));
    }

}
