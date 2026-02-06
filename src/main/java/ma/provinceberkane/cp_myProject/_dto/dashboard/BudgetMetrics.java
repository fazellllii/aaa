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
public class BudgetMetrics {
    @Builder.Default
    private double totalBudget = 0.0;
    @Builder.Default
    private double allocatedBudget = 0.0;
    @Builder.Default
    private double spentBudget = 0.0;
    @Builder.Default
    private double totalSpent = 0.0;
    @Builder.Default
    private double remainingBudget = 0.0;
    @Builder.Default
    private double budgetVariance = 0.0;
    @Builder.Default
    private double budgetUtilizationRate = 0.0;
    @Builder.Default
    private double budgetVarianceRate = 0.0;
    @Builder.Default
    private Map<String, Double> budgetByPhase = new HashMap<>();
    @Builder.Default
    private Map<String, Double> budgetByYear = new HashMap<>();
    @Builder.Default
    private Map<String, Double> budgetBySector = new HashMap<>();
    @Builder.Default
    private Map<String, Double> budgetByODD = new HashMap<>();
    @Builder.Default
    private Map<String, Double> budgetByProgramme = new HashMap<>();
    @Builder.Default
    private List<SectorBudgetItem> sectorBudgetDetails = new ArrayList<>();
    @Builder.Default
    private List<BudgetTrendPoint> monthlyBudgetTrend = new ArrayList<>();
    
    // Data quality indicators
    @Builder.Default
    private int lotsWithConsumedRate = 0;  // Lots with actual consumedBudgetBRate
    @Builder.Default
    private int lotsUsingPhysicalRateFallback = 0;  // Lots where physical rate was used as budget proxy
    @Builder.Default
    private int lotsWithoutBudgetData = 0;  // Lots with no budget consumption data
    @Builder.Default
    private boolean budgetDataIsEstimated = false;  // True if any budget data uses fallback calculation

    // Computed methods
    public double getBudgetExecutionRate() {
        return totalBudget > 0 ? (spentBudget / totalBudget) * 100 : 0.0;
    }
}
