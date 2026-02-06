package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Marché information displayed in drill-down dialog
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarcheInfo {
    private String id;
    private String intitule;
    private String numeroMarche;
    private String componentName;
    private String status;
    private Double budget;
    private Double physicalRate;
    private String deadline;
    private Integer daysRemaining;
    private String projectManager;
}
