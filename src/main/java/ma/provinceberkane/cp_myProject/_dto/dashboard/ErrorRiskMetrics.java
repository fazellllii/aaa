package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorRiskMetrics {
    @Builder.Default
    private int totalErrors = 0;
    @Builder.Default
    private int unresolvedErrors = 0;
    @Builder.Default
    private int criticalErrors = 0;
    @Builder.Default
    private int criticalIssues = 0;
    @Builder.Default
    private int warningErrors = 0;
    @Builder.Default
    private int projectsWithIssues = 0;
    @Builder.Default
    private Map<String, Integer> errorsByModule = new HashMap<>();
    @Builder.Default
    private Map<Integer, Integer> errorsByStatusCode = new HashMap<>();
    @Builder.Default
    private Map<String, Integer> errorsByHour = new HashMap<>();
    @Builder.Default
    private double errorResolutionRate = 0.0;
    @Builder.Default
    private List<RiskItem> topRisks = new ArrayList<>();
    @Builder.Default
    private List<RiskItem> riskItems = new ArrayList<>();
}
