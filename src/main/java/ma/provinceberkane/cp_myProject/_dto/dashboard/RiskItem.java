package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskItem {
    private String projectId;
    private String projectName;
    private String riskType;
    @Builder.Default
    private String severity = "LOW"; // HIGH, MEDIUM, LOW
    private String description;
    private String identifiedDate;
}
