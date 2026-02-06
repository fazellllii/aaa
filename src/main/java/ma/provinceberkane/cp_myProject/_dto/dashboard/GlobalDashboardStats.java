package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlobalDashboardStats {
    @Builder.Default
    private ProjectMetrics projectMetrics = new ProjectMetrics();
    @Builder.Default
    private BudgetMetrics budgetMetrics = new BudgetMetrics();
    @Builder.Default
    private TimelineMetrics timelineMetrics = new TimelineMetrics();
    @Builder.Default
    private ResourceMetrics resourceMetrics = new ResourceMetrics();
    @Builder.Default
    private ErrorRiskMetrics errorRiskMetrics = new ErrorRiskMetrics();
    @Builder.Default
    private PhaseDistribution phaseDistribution = new PhaseDistribution();
    @Builder.Default
    private TrendData trendData = new TrendData();
    @Builder.Default
    private List<TopPerformer> topPerformers = new ArrayList<>();
    @Builder.Default
    private List<RecentActivity> recentActivities = new ArrayList<>();
}
