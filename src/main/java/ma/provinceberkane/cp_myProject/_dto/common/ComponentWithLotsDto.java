package ma.provinceberkane.cp_myProject._dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;

import java.util.List;

/**
 * DTO for displaying components in "Liste des Marchés" page.
 * Includes component info, associated lots, and phase information.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ComponentWithLotsDto {
    private String id;                      // Component ID
    private String name;                    // Component name (intitulé du marché)
    private InfoCompte infoCompte;          // User info (MOA/MOD)
    private List<CommuneDTO> communes;      // Communes
    private String documentName;            // Document name
    private String planningId;              // Planning phase ID
    
    // Lot-related fields
    private List<LotSummary> lots;          // List of lots for this component
    private int lotCount;                   // Number of lots
    private String numbMarch;               // N° du marché (from first lot or aggregated)
    private String titled;                  // Titled (from first lot if component has one)
    private String dateVisaTreasurer;       // Date visa treasurer (from first lot)
    
    // Phase information
    private String lastPhase;               // Current phase of the component/lot
    private String phaseStatus;             // Phase status
    
    /**
     * Summary of a lot for display purposes
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LotSummary {
        private String id;
        private String titled;
        private String numberLot;
        private String numbMarch;
        private String lastPhase;
    }
}
