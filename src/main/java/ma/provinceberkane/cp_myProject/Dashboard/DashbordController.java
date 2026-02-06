package ma.provinceberkane.cp_myProject.Dashboard;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.dashboard.*;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.PhaseStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/cp-my-project/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "API for managing Dashboard.")

public class DashbordController {
    private final DashbordService dashbordService;


    @GetMapping("/get-project")
    public Mono<Integer> getCountProject(@RequestParam(name = "phaseStatus") PhaseStatus phaseStatus) {
        return dashbordService.getCountProject(phaseStatus);
    }



    @GetMapping("/get-component")
    public Mono<Integer> getCountComponent() {
        return dashbordService.getCountComponent();
    }

    @Operation(summary = "Get global dashboard statistics")
    @GetMapping("/global-stats")
    public Mono<ResponseEntity<GlobalDashboardStats>> getGlobalStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String phaseStatus,
            @RequestParam(required = false) String sector,
            @RequestParam(required = false) String commune,
            @RequestParam(required = false) String projectManagerId,
            @RequestParam(required = false) String year,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "false") Boolean includeArchived) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .startDate(startDate)
                .endDate(endDate)
                .phaseStatus(phaseStatus)
                .sector(sector)
                .commune(commune)
                .projectManagerId(projectManagerId)
                .year(year)
                .status(status)
                .includeArchived(includeArchived)
                .build();
        
        return dashbordService.getGlobalStats(filter)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.ok(new GlobalDashboardStats()));
    }

    @Operation(summary = "Get marchés by status for drill-down")
    @GetMapping("/marches-by-status")
    public Mono<ResponseEntity<java.util.List<MarcheInfo>>> getMarchesByStatus(
            @RequestParam String status,
            @RequestParam(required = false) String year,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .year(year)
                .startDate(startDate)
                .endDate(endDate)
                .status(status)
                .build();
        
        return dashbordService.getMarchesByStatus(status, filter)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.ok(java.util.Collections.emptyList()));
    }

    @Operation(summary = "Get project metrics")
    @GetMapping("/project-metrics")
    public Mono<ResponseEntity<ProjectMetrics>> getProjectMetrics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String phaseStatus,
            @RequestParam(required = false) String year) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .startDate(startDate)
                .endDate(endDate)
                .phaseStatus(phaseStatus)
                .year(year)
                .build();
        
        return dashbordService.getProjectMetrics(filter)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.ok(new ProjectMetrics()));
    }

    @Operation(summary = "Get budget metrics")
    @GetMapping("/budget-metrics")
    public Mono<ResponseEntity<BudgetMetrics>> getBudgetMetrics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String year) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .startDate(startDate)
                .endDate(endDate)
                .year(year)
                .build();
        
        return dashbordService.getBudgetMetrics(filter)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.ok(new BudgetMetrics()));
    }

    @Operation(summary = "Get timeline metrics")
    @GetMapping("/timeline-metrics")
    public Mono<ResponseEntity<TimelineMetrics>> getTimelineMetrics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        return dashbordService.getTimelineMetrics(filter)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.ok(new TimelineMetrics()));
    }

    @Operation(summary = "Get resource metrics")
    @GetMapping("/resource-metrics")
    public Mono<ResponseEntity<ResourceMetrics>> getResourceMetrics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        return dashbordService.getResourceMetrics(filter)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.ok(new ResourceMetrics()));
    }

    @Operation(summary = "Get error and risk metrics")
    @GetMapping("/error-risk-metrics")
    public Mono<ResponseEntity<ErrorRiskMetrics>> getErrorRiskMetrics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        return dashbordService.getErrorRiskMetrics(filter)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.ok(new ErrorRiskMetrics()));
    }

    @Operation(summary = "Get phase distribution")
    @GetMapping("/phase-distribution")
    public Mono<ResponseEntity<PhaseDistribution>> getPhaseDistribution(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        return dashbordService.getPhaseDistribution(filter)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.ok(new PhaseDistribution()));
    }

    @Operation(summary = "Get trend data")
    @GetMapping("/trend-data")
    public Mono<ResponseEntity<TrendData>> getTrendData(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        return dashbordService.getTrendData(filter)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.ok(new TrendData()));
    }

    @Operation(summary = "Export dashboard as PDF")
    @GetMapping("/export/pdf")
    public Mono<ResponseEntity<byte[]>> exportPdf(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String phaseStatus,
            @RequestParam(required = false) String year) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .startDate(startDate)
                .endDate(endDate)
                .phaseStatus(phaseStatus)
                .year(year)
                .build();
        
        return dashbordService.exportPdf(filter)
                .map(bytes -> ResponseEntity.ok()
                        .header("Content-Disposition", "attachment; filename=dashboard-export.pdf")
                        .header("Content-Type", "application/pdf")
                        .body(bytes));
    }

    @Operation(summary = "Export dashboard as Excel")
    @GetMapping("/export/excel")
    public Mono<ResponseEntity<byte[]>> exportExcel(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String phaseStatus,
            @RequestParam(required = false) String year) {
        
        DashboardFilter filter = DashboardFilter.builder()
                .startDate(startDate)
                .endDate(endDate)
                .phaseStatus(phaseStatus)
                .year(year)
                .build();
        
        return dashbordService.exportExcel(filter)
                .map(bytes -> ResponseEntity.ok()
                        .header("Content-Disposition", "attachment; filename=dashboard-export.xlsx")
                        .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                        .body(bytes));
    }
}
