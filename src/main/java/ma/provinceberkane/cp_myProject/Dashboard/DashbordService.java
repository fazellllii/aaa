package ma.provinceberkane.cp_myProject.Dashboard;

import ma.provinceberkane.cp_myProject._dto.dashboard.*;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.PhaseStatus;
import reactor.core.publisher.Mono;

import java.util.List;

public interface DashbordService {
    Mono<Integer> getCountProject( PhaseStatus phaseStatus);

    Mono<Integer> getCountComponent();

    // Global Dashboard Stats
    Mono<GlobalDashboardStats> getGlobalStats(DashboardFilter filter);
    Mono<ProjectMetrics> getProjectMetrics(DashboardFilter filter);
    Mono<BudgetMetrics> getBudgetMetrics(DashboardFilter filter);
    Mono<TimelineMetrics> getTimelineMetrics(DashboardFilter filter);
    Mono<ResourceMetrics> getResourceMetrics(DashboardFilter filter);
    Mono<ErrorRiskMetrics> getErrorRiskMetrics(DashboardFilter filter);
    Mono<PhaseDistribution> getPhaseDistribution(DashboardFilter filter);
    Mono<TrendData> getTrendData(DashboardFilter filter);
    
    // Marchés by status for drill-down
    Mono<List<MarcheInfo>> getMarchesByStatus(String status, DashboardFilter filter);

    // Export methods
    Mono<byte[]> exportPdf(DashboardFilter filter);
    Mono<byte[]> exportExcel(DashboardFilter filter);
}
