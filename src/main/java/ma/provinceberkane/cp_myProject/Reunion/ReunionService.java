package ma.provinceberkane.cp_myProject.Reunion;

import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._dto.reunion.Meeting;
import ma.provinceberkane.cp_myProject._dto.reunion.Reunion;
import ma.provinceberkane.cp_myProject._dto.reunion.support.*;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReunionService {
    Flux<Meeting> getMeeting();

    Flux<CaseDestinataire> getCaseDestinataire();

    Mono<Meeting> save(Meeting meeting);

    Flux<Reunion> getReunion(Integer month, Integer year);

    Flux<MeetingInstruction> getInstruction();
//    Mono<List<String>> getSortieByTechnicianId(String idTec);

    Mono<MeetingInstruction> saveMeetingInstruction(MeetingInstruction motif);

    Flux<MeetingDto> getInstructionsByTechnicianId(String idTec);

    Mono<Void> updateStatus(String meetingId, Status status);

    Flux<MeetingDto> getById(Integer id);

    Mono<Void> deleteById(String id);

    Flux<MeetingDto> getByInstructionIdOrMeetingDate(String instructionId, String meetingDate);

    Flux<MeetingDto> getByInstructionIdAndMeetingDate(String instructionId, String meetingDate);

    Mono<Void> MeetingDescription(String meetingId, String description);

    Flux<String> getDate();

    Mono<GovernorInstruction> saveGovernorInstruction(GovernorInstruction governorInstruction);

    Mono<PageSupport<GovernorInstruction>> getGovernorInstructionByPlanningId(String id, int page, int size);

    Mono<PageSupport<GovernorInstruction>> getGovernorInstructionByPlanningIdAndEmptyAction( int page, int size);

    Mono<Void> deleteGouvernorInstructionById(String id);

    Flux<GovernorInstruction> getGovernorInstructionByLotId(String id);

   Flux<ReservedSuiteStatus> getReservedSuiteStatus();

    Mono<ReservedSuiteStatus> saveReservedSuiteStatus(ReservedSuiteStatus reservedSuiteStatus);



    Mono<PageSupport<GovernorInstructionDto>> getGovernorInstructionByEntrepriseId(String id, int page, int size);

    Mono<PageSupport<GovernorInstructionwithplaningDto>> getGovernorInstruction(int page, int size);

    Flux<GovernorInstructionDto> getGovernorInstructionsByTechnicianId(String idTec);


    Mono<Lot> getLotByIdV2(String id);

    Mono<CaseDestinataireDTO> getCaseDestinataireByLotId(String lotId);


    Mono<PageSupport<GovernorInstruction>> getGovernorInstructionByEmptyActionAndEnterpriseId(String enterpriseId, int page, int size);

    Mono<Void> updateGovernorInstruction(String enterpriseId, String governorInstructionId);
    
    /**
     * Get all distinct Marché numbers in the system
     */
    Flux<String> getDistinctMarcheNumbers();
    
    /**
     * Get all lots belonging to a specific Marché
     */
    Flux<Lot> getLotsByMarcheNumber(String marcheNumber);
    
    /**
     * Get unread instructions for MOA users (where moaReadAt is null)
     */
    Mono<PageSupport<GovernorInstruction>> getUnreadInstructionsByMoa(int page, int size);
    
    /**
     * Mark an instruction as read by MOA user
     */
    Mono<Void> markInstructionReadByMoa(String instructionId);
    
    /**
     * Create an instruction for a Marché and propagate it to all its Lots.
     * This method:
     * 1. Fetches all lots belonging to the specified Marché
     * 2. Creates instruction records for each lot
     * 3. Creates recipient records for all enterprises associated with those lots
     * 4. Returns the propagation details
     */
    Mono<ma.provinceberkane.cp_myProject._dto.reunion.MarcheInstructionResponse> createInstructionForMarche(
            ma.provinceberkane.cp_myProject._dto.reunion.MarcheInstructionRequest request);

    // ============================================================================
    // INSTRUCTION RESPONSE ENDPOINTS (Proxy to my_project_reunion service)
    // ============================================================================

    /**
     * Save an instruction response (Enterprise view - with authorization header)
     */
    Mono<Object> saveInstructionResponse(Object response, String enterpriseId);

    /**
     * Get instruction responses filtered by enterprise
     */
    Flux<Object> getInstructionResponses(String instructionId, String enterpriseId);

    /**
     * Get ALL instruction responses (Admin/TopManager view - no enterprise filter)
     */
    Flux<Object> getAllInstructionResponses(String instructionId);

    /**
     * Save an instruction response as Admin/Top Manager (bypasses enterprise authorization)
     */
    Mono<Object> saveInstructionResponseAsAdmin(Object response, String enterpriseName);
}
