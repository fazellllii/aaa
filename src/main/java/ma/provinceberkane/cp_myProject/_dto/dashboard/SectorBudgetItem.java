package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for detailed sector budget with full project information.
 * Used in the budget by sector chart to display full project names and market numbers.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SectorBudgetItem {
    private String projectName;
    private String numeroMarche;
    private String fullLabel;
    private Double budget;
    private String odd;
    private String programme;
}
