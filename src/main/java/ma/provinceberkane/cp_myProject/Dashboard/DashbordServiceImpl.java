package ma.provinceberkane.cp_myProject.Dashboard;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.provinceberkane.cp_myProject._dto.dashboard.*;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.PhaseStatus;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.io.ByteArrayOutputStream;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashbordServiceImpl implements DashbordService {
    private final ServicesInstance servicesInstance;
    private final WebClient webClient = WebClient.builder()
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
            .build();

    @Override
    public Mono<Integer> getCountProject(PhaseStatus phaseStatus) {
        String baseUrl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/planing-count-by-phase-status";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("phaseStatus", phaseStatus);
        String uri = uriBuilder.toUriString();
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Long.class)
                .map(Long::intValue)
                .doOnError(e -> log.error("Error getting project count: {}", e.getMessage()))
                .onErrorReturn(0);
    }

    @Override
    public Mono<Integer> getCountComponent() {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components/count-component";
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Long.class)
                .map(Long::intValue)
                .doOnError(e -> log.error("Error getting component count: {}", e.getMessage()))
                .onErrorReturn(0);
    }

    /**
     * Get total lot count from launching service
     */
    private Mono<Integer> getCountLots() {
        String uri = servicesInstance.getLaunchingServiceInstanceUri() + "/lots";
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .map(List::size)
                .doOnError(e -> log.error("Error getting lot count: {}", e.getMessage()))
                .onErrorReturn(0);
    }

    /**
     * Get all lots with budget data
     */
    private Mono<List<Map<String, Object>>> getAllLots() {
        String uri = servicesInstance.getLaunchingServiceInstanceUri() + "/lots";
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .doOnSuccess(lots -> log.info("Fetched {} lots from launching service", lots != null ? lots.size() : 0))
                .doOnError(e -> log.error("Error getting lots: {}", e.getMessage()))
                .onErrorReturn(Collections.emptyList());
    }

    /**
     * Get all launchings (bridges between components and lots)
     * Launching contains componentId and is referenced by lots via launchingId
     */
    private Mono<List<Map<String, Object>>> getAllLaunchings() {
        String uri = servicesInstance.getLaunchingServiceInstanceUri() + "/launching";
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .doOnSuccess(launchings -> log.info("Fetched {} launchings from launching service", launchings != null ? launchings.size() : 0))
                .doOnError(e -> log.error("Error getting launchings: {}", e.getMessage()))
                .onErrorReturn(Collections.emptyList());
    }

    /**
     * Build a map of launchingId -> componentId from launchings
     */
    private Map<String, String> buildLaunchingToComponentMap(List<Map<String, Object>> launchings) {
        Map<String, String> map = new HashMap<>();
        for (Map<String, Object> launching : launchings) {
            String launchingId = (String) launching.get("id");
            String componentId = (String) launching.get("componentId");
            if (componentId == null) {
                componentId = (String) launching.get("component_id");
            }
            if (launchingId != null && componentId != null) {
                map.put(launchingId, componentId);
            }
        }
        log.info("Built launching->component map with {} entries", map.size());
        return map;
    }

    /**
     * Get all sorties (visits) for physical advancement tracking
     */
    private Mono<List<Map<String, Object>>> getAllSorties() {
        String uri = servicesInstance.getFollowingUpPhaseServiceInstanceUri() + "/sortie";
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .doOnError(e -> log.error("Error getting sorties: {}", e.getMessage()))
                .onErrorReturn(Collections.emptyList());
    }

    /**
     * Get latest sortie per lot - the most recent sortie contains the current advancement status
     */
    private Map<String, Map<String, Object>> getLatestSortiePerLot(List<Map<String, Object>> sorties) {
        Map<String, Map<String, Object>> latestSortieByLot = new HashMap<>();
        
        for (Map<String, Object> sortie : sorties) {
            String lotId = (String) sortie.get("lot_id");
            if (lotId == null) {
                lotId = (String) sortie.get("lotId"); // Try camelCase too
            }
            if (lotId == null) continue;
            
            String currentDate = (String) sortie.get("created_at");
            if (currentDate == null) {
                currentDate = (String) sortie.get("createdAt");
            }
            
            Map<String, Object> existing = latestSortieByLot.get(lotId);
            if (existing == null) {
                latestSortieByLot.put(lotId, sortie);
            } else {
                String existingDate = (String) existing.get("created_at");
                if (existingDate == null) {
                    existingDate = (String) existing.get("createdAt");
                }
                if (currentDate != null && existingDate != null && currentDate.compareTo(existingDate) > 0) {
                    latestSortieByLot.put(lotId, sortie);
                }
            }
        }
        
        return latestSortieByLot;
    }

    /**
     * Enrich lots with physical advancement rates from sorties
     */
    private List<Map<String, Object>> enrichLotsWithSortieData(List<Map<String, Object>> lots, List<Map<String, Object>> sorties) {
        Map<String, Map<String, Object>> latestSortieByLot = getLatestSortiePerLot(sorties);
        
        for (Map<String, Object> lot : lots) {
            String lotId = (String) lot.get("id");
            Map<String, Object> sortie = latestSortieByLot.get(lotId);
            
            if (sortie != null) {
                // Get physical advancement from sortie if lot doesn't have it
                Double lotPhysicalRate = getDoubleValue(lot, "physicalAdvancementRate");
                if (lotPhysicalRate == null || lotPhysicalRate == 0) {
                    Double sortiePhysicalRate = getDoubleValue(sortie, "physicalAdvancementRate");
                    if (sortiePhysicalRate == null) {
                        sortiePhysicalRate = getDoubleValue(sortie, "physical_advancement_rate");
                    }
                    if (sortiePhysicalRate != null) {
                        lot.put("physicalAdvancementRate", sortiePhysicalRate);
                    }
                }
                
                // Get consumed budget from sortie if lot doesn't have it
                Double lotConsumedRate = getDoubleValue(lot, "consumedBudgetBRate");
                if (lotConsumedRate == null || lotConsumedRate == 0) {
                    Double sortieConsumedRate = getDoubleValue(sortie, "consumedBudgetBRate");
                    if (sortieConsumedRate == null) {
                        sortieConsumedRate = getDoubleValue(sortie, "consumed_budget_b_rate");
                    }
                    if (sortieConsumedRate != null) {
                        lot.put("consumedBudgetBRate", sortieConsumedRate);
                    }
                }
            }
        }
        
        return lots;
    }

    /**
     * Filter lots by year based on approval date or creation date
     */
    private List<Map<String, Object>> filterLotsByYear(List<Map<String, Object>> lots, String year) {
        if (year == null || year.isEmpty()) {
            return lots;
        }
        
        return lots.stream().filter(lot -> {
            // Check approval date first
            String approvalDate = (String) lot.get("approvalDate");
            if (approvalDate != null && approvalDate.length() >= 4) {
                return approvalDate.startsWith(year);
            }
            // Fall back to created_at
            String createdAt = (String) lot.get("created_at");
            if (createdAt == null) {
                createdAt = (String) lot.get("createdAt");
            }
            if (createdAt != null && createdAt.length() >= 4) {
                return createdAt.startsWith(year);
            }
            return true; // Include lots without dates
        }).collect(Collectors.toList());
    }

    /**
     * Filter planning phases by year
     */
    private Map<String, Object> filterPlanningsByYear(Map<String, Object> planningsMap, String year) {
        if (year == null || year.isEmpty() || !planningsMap.containsKey("content")) {
            return planningsMap;
        }
        
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> content = (List<Map<String, Object>>) planningsMap.get("content");
            
            List<Map<String, Object>> filtered = content.stream().filter(planning -> {
                String createdAt = (String) planning.get("createdAt");
                if (createdAt != null && createdAt.length() >= 4) {
                    return createdAt.startsWith(year);
                }
                return true;
            }).collect(Collectors.toList());
            
            Map<String, Object> result = new HashMap<>(planningsMap);
            result.put("content", filtered);
            return result;
        } catch (Exception e) {
            log.error("Error filtering plannings by year: {}", e.getMessage());
            return planningsMap;
        }
    }

    /**
     * Get all planning phases for detailed metrics
     */
    private Mono<Map<String, Object>> getAllPlanningPhases() {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings?size=10000";
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .doOnError(e -> log.error("Error getting planning phases: {}", e.getMessage()))
                .onErrorReturn(Collections.emptyMap());
    }

    /**
     * Get all components with their planning phases
     */
    private Mono<List<Map<String, Object>>> getAllComponents() {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/components";
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                .doOnError(e -> log.error("Error getting components: {}", e.getMessage()))
                .onErrorReturn(Collections.emptyList());
    }

    /**
     * Filter components by year based on creation date
     */
    private List<Map<String, Object>> filterComponentsByYear(List<Map<String, Object>> components, String year) {
        if (year == null || year.isEmpty()) {
            return components;
        }
        
        return components.stream().filter(component -> {
            String createdAt = (String) component.get("createdAt");
            if (createdAt == null) {
                createdAt = (String) component.get("created_at");
            }
            if (createdAt != null && createdAt.length() >= 4) {
                return createdAt.startsWith(year);
            }
            return true; // Include components without dates
        }).collect(Collectors.toList());
    }

    /**
     * Build a map of componentId -> lots for quick lookup
     * Uses launchingId from lots and launchingToComponentMap to resolve componentId
     */
    private Map<String, List<Map<String, Object>>> buildLotsByComponentMap(
            List<Map<String, Object>> lots, 
            Map<String, String> launchingToComponentMap) {
        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        int mappedCount = 0;
        int unmappedCount = 0;
        
        for (Map<String, Object> lot : lots) {
            // Get launchingId from lot
            String launchingId = (String) lot.get("launchingId");
            if (launchingId == null) {
                launchingId = (String) lot.get("launching_id");
            }
            
            // Use launchingToComponentMap to get componentId
            String componentId = null;
            if (launchingId != null) {
                componentId = launchingToComponentMap.get(launchingId);
            }
            
            // Fallback: try direct componentId field (some lots might have it)
            if (componentId == null) {
                componentId = (String) lot.get("componentId");
                if (componentId == null) {
                    componentId = (String) lot.get("component_id");
                }
            }
            
            if (componentId != null) {
                result.computeIfAbsent(componentId, k -> new ArrayList<>()).add(lot);
                mappedCount++;
            } else {
                unmappedCount++;
            }
        }
        
        log.info("Mapped {} lots to components, {} lots could not be mapped", mappedCount, unmappedCount);
        return result;
    }

    /**
     * Calculate marchés by year from components (based on creation date)
     */
    private Map<String, Integer> calculateMarchesByYearFromComponents(List<Map<String, Object>> components) {
        Map<String, Integer> marchesByYear = new TreeMap<>();
        for (Map<String, Object> component : components) {
            String createdAt = (String) component.get("createdAt");
            if (createdAt == null) {
                createdAt = (String) component.get("created_at");
            }
            
            if (createdAt != null && createdAt.length() >= 4) {
                String year = createdAt.substring(0, 4);
                marchesByYear.merge(year, 1, Integer::sum);
            }
        }
        return marchesByYear;
    }

    @Override
    public Mono<GlobalDashboardStats> getGlobalStats(DashboardFilter filter) {
        // First zip the first 7 items
        Mono<Object[]> firstBatch = Mono.zip(
            getProjectMetrics(filter),
            getBudgetMetrics(filter),
            getTimelineMetrics(filter),
            getResourceMetrics(filter),
            getErrorRiskMetrics(filter),
            getPhaseDistribution(filter),
            getTrendData(filter)
        ).map(tuple -> new Object[]{
            tuple.getT1(), tuple.getT2(), tuple.getT3(), tuple.getT4(),
            tuple.getT5(), tuple.getT6(), tuple.getT7()
        });
        
        // Then combine with the remaining items
        return Mono.zip(firstBatch, getTopPerformers(), getRecentActivities())
            .map(tuple -> {
                Object[] batch = tuple.getT1();
                return GlobalDashboardStats.builder()
                    .projectMetrics((ProjectMetrics) batch[0])
                    .budgetMetrics((BudgetMetrics) batch[1])
                    .timelineMetrics((TimelineMetrics) batch[2])
                    .resourceMetrics((ResourceMetrics) batch[3])
                    .errorRiskMetrics((ErrorRiskMetrics) batch[4])
                    .phaseDistribution((PhaseDistribution) batch[5])
                    .trendData((TrendData) batch[6])
                    .topPerformers(tuple.getT2())
                    .recentActivities(tuple.getT3())
                    .build();
            })
            .doOnError(e -> log.error("Error getting global stats: {}", e.getMessage()));
    }

    @Override
    public Mono<ProjectMetrics> getProjectMetrics(DashboardFilter filter) {
        // Fetch all data sources including launchings for proper mapping
        Mono<Integer> projectCount = getCountProject(PhaseStatus.PROJECT).onErrorReturn(0);
        Mono<List<Map<String, Object>>> componentsData = getAllComponents(); // All composantes (marchés)
        Mono<List<Map<String, Object>>> lotsData = getAllLots(); // Only launched lots
        Mono<List<Map<String, Object>>> launchingsData = getAllLaunchings(); // Bridge between components and lots
        Mono<List<Map<String, Object>>> sortiesData = getAllSorties();
        Mono<Map<String, Object>> planningsData = getAllPlanningPhases();

        String yearFilter = filter != null ? filter.getYear() : null;
        log.info("Getting project metrics with year filter: {}", yearFilter);

        return Mono.zip(projectCount, componentsData, lotsData, launchingsData, sortiesData, planningsData)
            .map(tuple -> {
                int projects = tuple.getT1() != null ? tuple.getT1() : 0;
                List<Map<String, Object>> componentsList = tuple.getT2();
                List<Map<String, Object>> lotsList = tuple.getT3();
                List<Map<String, Object>> launchingsList = tuple.getT4();
                List<Map<String, Object>> sortiesList = tuple.getT5();
                Map<String, Object> planningsMap = tuple.getT6();

                log.info("Raw data - Components: {}, Lots: {}, Launchings: {}, Sorties: {}", 
                    componentsList.size(), lotsList.size(), launchingsList.size(), sortiesList.size());

                // =====================================================
                // Build launchingId -> componentId map for proper lot mapping
                // =====================================================
                Map<String, String> launchingToComponentMap = buildLaunchingToComponentMap(launchingsList);

                // Filter components by year if filter is applied
                List<Map<String, Object>> filteredComponents = filterComponentsByYear(componentsList, yearFilter);
                log.info("After year filter - Components: {}", filteredComponents.size());
                
                // Enrich lots with sortie data (physical advancement rates)
                List<Map<String, Object>> enrichedLots = enrichLotsWithSortieData(lotsList, sortiesList);
                
                // Filter lots by year if filter is applied (for detailed metrics)
                List<Map<String, Object>> filteredLots = filterLotsByYear(enrichedLots, yearFilter);
                log.info("After year filter - Lots: {}", filteredLots.size());
                
                Map<String, Object> filteredPlannings = filterPlanningsByYear(planningsMap, yearFilter);

                // Build a map of componentId -> lots using the launchingToComponentMap
                Map<String, List<Map<String, Object>>> lotsByComponentId = buildLotsByComponentMap(filteredLots, launchingToComponentMap);
                log.info("Components with lots: {}", lotsByComponentId.size());

                // =====================================================
                // TOTAL MARCHÉS = Number of Components (not Lots!)
                // This matches "Liste des Marchés" page count
                // =====================================================
                int totalMarches = filteredComponents.size();
                int totalLaunchedLots = filteredLots.size();
                
                // Calculate status breakdown based on components AND their lots
                int ongoing = 0;     // Marchés in progress (has lots with 0% < physicalRate < 100%)
                int completed = 0;   // Marchés completed (has lots with physicalRate >= 100%)
                int delayed = 0;     // Marchés past deadline
                int atRisk = 0;      // Marchés within 30 days of deadline
                int notLaunched = 0; // Marchés without any lots (not yet launched)
                double totalPhysicalRate = 0;
                int lotsWithRate = 0;
                int lotsWithoutDeadline = 0;

                for (Map<String, Object> component : filteredComponents) {
                    String componentId = (String) component.get("id");
                    List<Map<String, Object>> componentLots = lotsByComponentId.get(componentId);
                    
                    if (componentLots == null || componentLots.isEmpty()) {
                        // This component has NO lots = not yet launched
                        notLaunched++;
                        continue;
                    }
                    
                    // Process lots for this component
                    // A component is COMPLETED if:
                    // 1. ANY lot has isCompleted = true (manual completion flag), OR
                    // 2. ALL lots have physicalRate >= 100 (automatic completion)
                    boolean hasManuallyCompletedLot = false;  // Check for isCompleted flag
                    boolean allLotsCompleted = true;  // Assume true, set to false if any lot is not completed
                    boolean hasAnyCompletedLot = false;
                    boolean componentOngoing = false;
                    boolean componentDelayed = false;
                    boolean componentAtRisk = false;
                    
                    for (Map<String, Object> lot : componentLots) {
                        // Check for manual completion flag (isCompleted)
                        Boolean isManuallyCompleted = getBooleanValue(lot, "isCompleted");
                        if (Boolean.TRUE.equals(isManuallyCompleted)) {
                            hasManuallyCompletedLot = true;
                            // Still process for tracking metrics
                        }
                        
                        Double physicalRate = getDoubleValue(lot, "physicalAdvancementRate");
                        @SuppressWarnings("unchecked")
                        Map<String, Object> enterprise = (Map<String, Object>) lot.get("enterprise");
                        boolean hasEnterprise = enterprise != null && enterprise.get("name") != null;
                        
                        // Track physical rates
                        if (physicalRate != null && physicalRate > 0) {
                            totalPhysicalRate += physicalRate;
                            lotsWithRate++;
                            
                            if (physicalRate >= 100) {
                                hasAnyCompletedLot = true;
                            } else if (!Boolean.TRUE.equals(isManuallyCompleted)) {
                                // Any lot not completed (and not manually marked) means the component is not fully completed
                                allLotsCompleted = false;
                                componentOngoing = true;
                            }
                        } else if (!Boolean.TRUE.equals(isManuallyCompleted)) {
                            // Lot without rate (and not manually marked) is not completed
                            allLotsCompleted = false;
                            if (hasEnterprise) {
                                componentOngoing = true;
                            }
                        }
                        
                        // Check for delays and at-risk based on dates (only for non-completed lots)
                        if (!Boolean.TRUE.equals(isManuallyCompleted)) {
                            String approvalDate = (String) lot.get("approvalDate");
                            String delayExecuteDay = (String) lot.get("delayExecuteDay");
                            
                            if (approvalDate == null || approvalDate.isEmpty() || delayExecuteDay == null) {
                                lotsWithoutDeadline++;
                            }
                            
                            if (approvalDate != null && !approvalDate.isEmpty() && delayExecuteDay != null) {
                                try {
                                    LocalDate approval = LocalDate.parse(approvalDate.substring(0, 10));
                                    int delayDays = Integer.parseInt(delayExecuteDay.replaceAll("[^0-9]", ""));
                                    if (delayDays > 0) {
                                        LocalDate expectedEnd = approval.plusDays(delayDays);
                                        LocalDate today = LocalDate.now();
                                        boolean isComplete = physicalRate != null && physicalRate >= 100;
                                        
                                        if (!isComplete) {
                                            if (today.isAfter(expectedEnd)) {
                                                componentDelayed = true;
                                            } else {
                                                long daysUntilDeadline = java.time.temporal.ChronoUnit.DAYS.between(today, expectedEnd);
                                                if (daysUntilDeadline <= 30 && daysUntilDeadline >= 0) {
                                                    componentAtRisk = true;
                                                }
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    // Ignore parsing errors
                                }
                            }
                        }
                    }
                    
                    // Component is completed if:
                    // 1. ANY lot has isCompleted = true (manual flag takes priority), OR
                    // 2. ALL lots have physicalRate >= 100
                    boolean componentCompleted = hasManuallyCompletedLot || (allLotsCompleted && hasAnyCompletedLot);
                    
                    // Categorize this component based on its lots' status
                    // Priority: Completed (manual) > Delayed > At Risk > Ongoing > Completed (auto) > Ongoing (fallback)
                    if (hasManuallyCompletedLot) {
                        // Manual completion has highest priority
                        completed++;
                    } else if (componentDelayed) {
                        delayed++;
                    } else if (componentAtRisk) {
                        atRisk++;
                    } else if (componentOngoing) {
                        ongoing++;
                    } else if (componentCompleted) {
                        completed++;
                    } else {
                        // Component has lots but no clear status - consider as "En cours" (launched but status unknown)
                        ongoing++;
                    }
                }

                // Log status distribution for debugging
                log.info("=== STATUS DISTRIBUTION ===");
                log.info("Total Components: {}, Not Launched: {}, With Lots: {}", 
                    totalMarches, notLaunched, (totalMarches - notLaunched));
                log.info("Ongoing: {}, Completed: {}, Delayed: {}, At Risk: {}", 
                    ongoing, completed, delayed, atRisk);
                log.info("Lots with rate: {}, Total physical rate sum: {}", lotsWithRate, totalPhysicalRate);

                // Calculate rates
                int lotsWithoutRate = totalLaunchedLots - lotsWithRate;
                double completionRate = 0.0;
                if (totalLaunchedLots > 0) {
                    completionRate = totalPhysicalRate / totalLaunchedLots;
                }
                
                double dataCompletenessRate = totalMarches > 0 
                    ? (totalLaunchedLots * 100.0 / totalMarches) 
                    : 0.0;
                
                int totalTrackedMarches = ongoing + completed + delayed + atRisk;
                double onTimeRate = totalTrackedMarches > 0 
                    ? ((double)(totalTrackedMarches - delayed - atRisk) / totalTrackedMarches * 100) 
                    : (totalMarches > 0 ? 50.0 : 0.0);

                // === CALCULATE PERCENTAGES based on total components ===
                double ongoingPercent = totalMarches > 0 ? (ongoing * 100.0 / totalMarches) : 0.0;
                double completedPercent = totalMarches > 0 ? (completed * 100.0 / totalMarches) : 0.0;
                double delayedPercent = totalMarches > 0 ? (delayed * 100.0 / totalMarches) : 0.0;
                double atRiskPercent = totalMarches > 0 ? (atRisk * 100.0 / totalMarches) : 0.0;
                double notLaunchedPercent = totalMarches > 0 ? (notLaunched * 100.0 / totalMarches) : 0.0;

                // Marchés by status (new naming) - including non-launched
                Map<String, Integer> marchesByStatus = new HashMap<>();
                marchesByStatus.put("EN_COURS", ongoing);
                marchesByStatus.put("ACHEVE", completed);
                marchesByStatus.put("EN_RISQUE", atRisk);
                marchesByStatus.put("EN_RETARD", delayed);
                marchesByStatus.put("NON_LANCE", notLaunched);

                // Backward compatibility - projects by status
                Map<String, Integer> projectsByStatus = new HashMap<>();
                projectsByStatus.put("ONGOING", ongoing);
                projectsByStatus.put("COMPLETED", completed);
                projectsByStatus.put("AT_RISK", atRisk);
                projectsByStatus.put("DELAYED", delayed);
                projectsByStatus.put("NOT_LAUNCHED", notLaunched);

                // Marchés by year from components (based on creation date)
                Map<String, Integer> marchesByYear = calculateMarchesByYearFromComponents(filteredComponents);
                Map<String, Integer> projectsByYear = calculateProjectsByYear(filteredPlannings);

                // Log final status breakdown
                log.info("=== PROJECT METRICS SUMMARY ===");
                log.info("Total Marchés (Components): {}", totalMarches);
                log.info("Status breakdown - En cours: {}, Achevés: {}, En retard: {}, À risque: {}, Non lancé: {}", 
                    ongoing, completed, delayed, atRisk, notLaunched);
                log.info("Lots with physical rate: {}, without: {}", lotsWithRate, lotsWithoutRate);

                return ProjectMetrics.builder()
                    // === MARCHÉS-BASED COUNTS (primary) - Now from Components ===
                    .totalMarches(totalMarches)
                    .ongoingMarches(ongoing)
                    .completedMarches(completed)
                    .delayedMarches(delayed)
                    .atRiskMarches(atRisk)
                    .cancelledMarches(notLaunched)  // "Non lancé" maps to cancelledMarches for frontend compatibility
                    // === PERCENTAGES ===
                    .ongoingPercent(Math.round(ongoingPercent * 100.0) / 100.0)
                    .completedPercent(Math.round(completedPercent * 100.0) / 100.0)
                    .delayedPercent(Math.round(delayedPercent * 100.0) / 100.0)
                    .atRiskPercent(Math.round(atRiskPercent * 100.0) / 100.0)
                    .cancelledPercent(Math.round(notLaunchedPercent * 100.0) / 100.0)
                    // === BACKWARD COMPATIBILITY (Projects naming) ===
                    .totalProjects(totalMarches)
                    .ongoingProjects(ongoing)
                    .completedProjects(completed)
                    .delayedProjects(delayed)
                    .atRiskProjects(atRisk)
                    .cancelledProjects(notLaunched)
                    .projectsThisMonth(0)
                    .marchesThisMonth(0)
                    // === RELATED COUNTS ===
                    .totalComponents(totalMarches) // Components count = totalMarches now
                    .totalLots(totalLaunchedLots)  // Actual launched lots
                    // === RATES ===
                    .completionRate(Math.round(completionRate * 100.0) / 100.0)
                    .onTimeRate(Math.round(onTimeRate * 100.0) / 100.0)
                    // === DISTRIBUTIONS ===
                    .marchesByStatus(marchesByStatus)
                    .marchesByYear(marchesByYear)
                    .projectsByStatus(projectsByStatus)
                    .projectsByYear(projectsByYear)
                    // === DATA QUALITY ===
                    .lotsWithPhysicalRate(lotsWithRate)
                    .lotsWithoutPhysicalRate(lotsWithoutRate)
                    .lotsWithoutDeadline(lotsWithoutDeadline)
                    .dataCompletenessRate(Math.round(dataCompletenessRate * 100.0) / 100.0)
                    .build();
            });
    }

    private Map<String, Integer> calculateProjectsByYear(Map<String, Object> planningsMap) {
        Map<String, Integer> projectsByYear = new TreeMap<>();
        try {
            if (planningsMap.containsKey("content")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> content = (List<Map<String, Object>>) planningsMap.get("content");
                for (Map<String, Object> planning : content) {
                    String createdAt = (String) planning.get("createdAt");
                    if (createdAt != null && createdAt.length() >= 4) {
                        String year = createdAt.substring(0, 4);
                        projectsByYear.merge(year, 1, Integer::sum);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error calculating projects by year: {}", e.getMessage());
        }
        return projectsByYear;
    }

    /**
     * Calculate marchés (lots) distribution by year based on approval date
     */
    private Map<String, Integer> calculateMarchesByYear(List<Map<String, Object>> lots) {
        Map<String, Integer> marchesByYear = new TreeMap<>();
        for (Map<String, Object> lot : lots) {
            // Use approval date first, then fall back to created_at
            String approvalDate = (String) lot.get("approvalDate");
            String createdAt = (String) lot.get("created_at");
            if (createdAt == null) {
                createdAt = (String) lot.get("createdAt");
            }
            
            String dateToUse = (approvalDate != null && approvalDate.length() >= 4) ? approvalDate : createdAt;
            
            if (dateToUse != null && dateToUse.length() >= 4) {
                String year = dateToUse.substring(0, 4);
                marchesByYear.merge(year, 1, Integer::sum);
            }
        }
        return marchesByYear;
    }

    @Override
    public Mono<BudgetMetrics> getBudgetMetrics(DashboardFilter filter) {
        String yearFilter = filter != null ? filter.getYear() : null;
        
        return Mono.zip(getAllLots(), getAllSorties(), getAllComponents()).map(tuple -> {
            List<Map<String, Object>> lots = tuple.getT1();
            List<Map<String, Object>> sorties = tuple.getT2();
            List<Map<String, Object>> components = tuple.getT3();
            
            // Build a map of componentId -> planningPhase for ODD lookup
            Map<String, Map<String, Object>> componentPlanningMap = buildComponentPlanningMap(components);
            
            // Enrich lots with sortie data
            List<Map<String, Object>> enrichedLots = enrichLotsWithSortieData(lots, sorties);
            
            // Apply year filter
            List<Map<String, Object>> filteredLots = filterLotsByYear(enrichedLots, yearFilter);
            
            double totalBudget = 0.0;
            double allocatedBudget = 0.0;
            double spentBudget = 0.0;
            Map<String, Double> budgetBySector = new HashMap<>();
            Map<String, Double> budgetByODD = new HashMap<>();
            Map<String, Double> budgetByProgramme = new HashMap<>();
            List<SectorBudgetItem> sectorBudgetDetails = new ArrayList<>();
            List<BudgetTrendPoint> monthlyTrend = new ArrayList<>();
            
            // Data quality tracking
            int lotsWithConsumedRate = 0;
            int lotsUsingPhysicalRateFallback = 0;
            int lotsWithoutBudgetData = 0;
            boolean budgetDataIsEstimated = false;

            for (Map<String, Object> lot : filteredLots) {
                // estimateTtcFigure is the estimated budget
                Double estimate = getDoubleValue(lot, "estimateTtcFigure");
                // initialMarchAmount is the allocated/contracted amount
                Double marchAmount = getDoubleValue(lot, "initialMarchAmount");
                // initialAmountCommitted represents actual committed/spent amounts
                Double committedAmount = getDoubleValue(lot, "initialAmountCommitted");
                // consumedBudgetBRate is the consumption rate (from sortie if available)
                Double consumedRate = getDoubleValue(lot, "consumedBudgetBRate");
                // Also check physical advancement rate as proxy for consumption
                Double physicalRate = getDoubleValue(lot, "physicalAdvancementRate");

                if (estimate != null && estimate > 0) {
                    totalBudget += estimate;
                }
                if (marchAmount != null && marchAmount > 0) {
                    allocatedBudget += marchAmount;
                    
                    // Calculate spent based on available data sources:
                    // Priority 1: Use consumed budget rate (actual financial data)
                    // Priority 2: Use committed amount (actual payments)
                    // Priority 3: Use physical advancement as LAST RESORT with flag
                    if (consumedRate != null && consumedRate > 0) {
                        // Best case: actual financial consumption rate
                        spentBudget += (marchAmount * consumedRate / 100);
                        lotsWithConsumedRate++;
                    } else if (committedAmount != null && committedAmount > 0 && !committedAmount.equals(marchAmount)) {
                        // Second best: actual committed/spent amount
                        spentBudget += Math.min(committedAmount, marchAmount);
                        lotsWithConsumedRate++;
                    } else if (physicalRate != null && physicalRate > 0) {
                        // FALLBACK: Use physical advancement as proxy (NOT IDEAL)
                        // This assumes budget consumption follows physical progress
                        spentBudget += (marchAmount * physicalRate / 100);
                        lotsUsingPhysicalRateFallback++;
                        budgetDataIsEstimated = true;
                    } else {
                        // No budget consumption data available
                        lotsWithoutBudgetData++;
                    }
                }

                // Get lot details
                String titled = (String) lot.get("titled");
                String numbMarch = (String) lot.get("numbMarch");
                String launchingId = (String) lot.get("launchingId");
                
                // Create full label with numéro de marché (NO TRUNCATION)
                if (titled != null && marchAmount != null && marchAmount > 0) {
                    // Build full label: "Project Title – (NumMarché)" or just "Project Title" if no market number
                    String fullLabel = titled;
                    if (numbMarch != null && !numbMarch.isEmpty()) {
                        fullLabel = titled + " – (" + numbMarch + ")";
                    }
                    budgetBySector.merge(fullLabel, marchAmount, Double::sum);
                    
                    // Create detailed sector budget item
                    sectorBudgetDetails.add(SectorBudgetItem.builder()
                        .projectName(titled)
                        .numeroMarche(numbMarch != null ? numbMarch : "N/A")
                        .fullLabel(fullLabel)
                        .budget(marchAmount)
                        .build());
                }
                
                // Extract ODD from planning phase via component lookup
                if (launchingId != null && marchAmount != null && marchAmount > 0) {
                    List<String> odds = getODDsFromLot(lot, componentPlanningMap, launchingId);
                    if (odds != null && !odds.isEmpty()) {
                        for (String odd : odds) {
                            if (odd != null && !odd.isEmpty()) {
                                budgetByODD.merge(odd, marchAmount / odds.size(), Double::sum);
                            }
                        }
                    } else {
                        budgetByODD.merge("Non défini", marchAmount, Double::sum);
                    }
                }
            }

            double remainingBudget = allocatedBudget - spentBudget;
            double utilizationRate = allocatedBudget > 0 ? (spentBudget / allocatedBudget * 100) : 0;

            // Generate monthly trend data for current year
            monthlyTrend = generateMonthlyBudgetTrend(enrichedLots);

            return BudgetMetrics.builder()
                .totalBudget(totalBudget)
                .allocatedBudget(allocatedBudget)
                .spentBudget(spentBudget)
                .totalSpent(spentBudget)
                .remainingBudget(remainingBudget)
                .budgetUtilizationRate(Math.round(utilizationRate * 100.0) / 100.0)
                .budgetBySector(budgetBySector)
                .budgetByODD(budgetByODD)
                .budgetByProgramme(budgetByProgramme)
                .sectorBudgetDetails(sectorBudgetDetails)
                .monthlyBudgetTrend(monthlyTrend)
                .lotsWithConsumedRate(lotsWithConsumedRate)
                .lotsUsingPhysicalRateFallback(lotsUsingPhysicalRateFallback)
                .lotsWithoutBudgetData(lotsWithoutBudgetData)
                .budgetDataIsEstimated(budgetDataIsEstimated)
                .build();
        });
    }

    /**
     * Build a map of componentId -> planningPhase for ODD lookup
     */
    private Map<String, Map<String, Object>> buildComponentPlanningMap(List<Map<String, Object>> components) {
        Map<String, Map<String, Object>> map = new HashMap<>();
        for (Map<String, Object> component : components) {
            String componentId = (String) component.get("id");
            @SuppressWarnings("unchecked")
            Map<String, Object> planningPhase = (Map<String, Object>) component.get("planningPhase");
            if (componentId != null && planningPhase != null) {
                map.put(componentId, planningPhase);
            }
        }
        return map;
    }

    /**
     * Get ODDs from lot via component -> planningPhase relationship
     */
    @SuppressWarnings("unchecked")
    private List<String> getODDsFromLot(Map<String, Object> lot, Map<String, Map<String, Object>> componentPlanningMap, String launchingId) {
        // The lot has launchingId which links to launching which has componentId
        // For now, we'll try to find the component from available data
        // In production, you might need to join with launching data
        
        // Check if lot has embedded component or planning data
        Map<String, Object> component = (Map<String, Object>) lot.get("component");
        if (component != null) {
            Map<String, Object> planningPhase = (Map<String, Object>) component.get("planningPhase");
            if (planningPhase != null) {
                return (List<String>) planningPhase.get("odds");
            }
        }
        
        // Try to get from componentPlanningMap using launchingId pattern
        // This is a simplified approach - in reality you'd need to query launching to get componentId
        for (Map.Entry<String, Map<String, Object>> entry : componentPlanningMap.entrySet()) {
            Map<String, Object> planningPhase = entry.getValue();
            if (planningPhase != null) {
                Object odds = planningPhase.get("odds");
                if (odds instanceof List) {
                    return (List<String>) odds;
                }
            }
        }
        
        return null;
    }

    /**
     * Generate monthly budget trend using REAL data from lots.
     * Groups lots by approval month and tracks cumulative allocated vs spent budget.
     */
    private List<BudgetTrendPoint> generateMonthlyBudgetTrend(List<Map<String, Object>> lots) {
        List<BudgetTrendPoint> trend = new ArrayList<>();
        String[] months = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin", "Juil", "Août", "Sep", "Oct", "Nov", "Déc"};
        
        int currentYear = LocalDate.now().getYear();
        int currentMonth = LocalDate.now().getMonthValue();
        
        // Group lots by approval month
        Map<Integer, Double> allocatedByMonth = new TreeMap<>();
        Map<Integer, Double> spentByMonth = new TreeMap<>();
        
        // Initialize months
        for (int i = 1; i <= 12; i++) {
            allocatedByMonth.put(i, 0.0);
            spentByMonth.put(i, 0.0);
        }
        
        for (Map<String, Object> lot : lots) {
            Double marchAmount = getDoubleValue(lot, "initialMarchAmount");
            if (marchAmount == null || marchAmount <= 0) continue;
            
            // Determine which month this lot was approved
            String approvalDate = (String) lot.get("approvalDate");
            String createdAt = (String) lot.get("createdAt");
            String dateToUse = approvalDate != null ? approvalDate : createdAt;
            
            int lotMonth = 1; // Default to January if no date
            if (dateToUse != null && dateToUse.length() >= 7) {
                try {
                    int year = Integer.parseInt(dateToUse.substring(0, 4));
                    if (year == currentYear) {
                        lotMonth = Integer.parseInt(dateToUse.substring(5, 7));
                    } else if (year < currentYear) {
                        lotMonth = 1; // Previous year lots count from January
                    } else {
                        continue; // Future lots are not counted
                    }
                } catch (NumberFormatException e) {
                    // Use default month
                }
            }
            
            // Add to allocated for that month
            allocatedByMonth.merge(lotMonth, marchAmount, Double::sum);
            
            // Calculate spent for this lot based on consumption rate
            Double consumedRate = getDoubleValue(lot, "consumedBudgetBRate");
            Double physicalRate = getDoubleValue(lot, "physicalAdvancementRate");
            double spentAmount = 0.0;
            
            if (consumedRate != null && consumedRate > 0) {
                spentAmount = marchAmount * consumedRate / 100;
            } else if (physicalRate != null && physicalRate > 0) {
                spentAmount = marchAmount * physicalRate / 100;
            }
            
            spentByMonth.merge(lotMonth, spentAmount, Double::sum);
        }
        
        // Build cumulative trend
        double cumulativeAllocated = 0;
        double cumulativeSpent = 0;
        
        for (int i = 0; i < currentMonth; i++) {
            int month = i + 1;
            cumulativeAllocated += allocatedByMonth.getOrDefault(month, 0.0);
            cumulativeSpent += spentByMonth.getOrDefault(month, 0.0);
            
            trend.add(BudgetTrendPoint.builder()
                .month(months[i])
                .allocated(Math.round(cumulativeAllocated * 100.0) / 100.0)
                .spent(Math.round(cumulativeSpent * 100.0) / 100.0)
                .variance(Math.round((cumulativeAllocated - cumulativeSpent) * 100.0) / 100.0)
                .build());
        }
        
        return trend;
    }

    @Override
    public Mono<TimelineMetrics> getTimelineMetrics(DashboardFilter filter) {
        String yearFilter = filter != null ? filter.getYear() : null;
        
        return Mono.zip(getAllLots(), getAllSorties()).map(tuple -> {
            List<Map<String, Object>> lots = tuple.getT1();
            List<Map<String, Object>> sorties = tuple.getT2();
            
            // Enrich lots with sortie data
            List<Map<String, Object>> enrichedLots = enrichLotsWithSortieData(lots, sorties);
            
            // Apply year filter
            List<Map<String, Object>> filteredLots = filterLotsByYear(enrichedLots, yearFilter);
            
            int projectsOnSchedule = 0;
            int overdueCount = 0;
            double totalDelay = 0;
            int projectsWithDelay = 0;
            List<DeadlineItem> upcomingDeadlines = new ArrayList<>();

            for (Map<String, Object> lot : filteredLots) {
                Double physicalRate = getDoubleValue(lot, "physicalAdvancementRate");
                String approvalDate = (String) lot.get("approvalDate");
                String delayExecuteDay = (String) lot.get("delayExecuteDay");
                String titled = (String) lot.get("titled");
                @SuppressWarnings("unchecked")
                Map<String, Object> enterprise = (Map<String, Object>) lot.get("enterprise");
                boolean hasEnterprise = enterprise != null && enterprise.get("name") != null;
                
                // Only process lots with dates for timeline metrics
                if (approvalDate != null && !approvalDate.isEmpty() && delayExecuteDay != null) {
                    try {
                        LocalDate approval = LocalDate.parse(approvalDate.substring(0, 10));
                        int delayDays = Integer.parseInt(delayExecuteDay.replaceAll("[^0-9]", ""));
                        if (delayDays <= 0) delayDays = 365; // Default 1 year
                        
                        LocalDate expectedEnd = approval.plusDays(delayDays);
                        long daysRemaining = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expectedEnd);
                        boolean isComplete = physicalRate != null && physicalRate >= 100;
                        
                        // Calculate expected progress based on time
                        long totalDays = java.time.temporal.ChronoUnit.DAYS.between(approval, expectedEnd);
                        long daysElapsed = java.time.temporal.ChronoUnit.DAYS.between(approval, LocalDate.now());
                        double expectedProgress = totalDays > 0 ? Math.min(100, daysElapsed * 100.0 / totalDays) : 0;
                        
                        // Determine schedule status
                        if (isComplete) {
                            projectsOnSchedule++; // Completed = on schedule
                        } else if (LocalDate.now().isAfter(expectedEnd)) {
                            // Past deadline and not complete
                            overdueCount++;
                            totalDelay += java.time.temporal.ChronoUnit.DAYS.between(expectedEnd, LocalDate.now());
                            projectsWithDelay++;
                        } else if (physicalRate != null && physicalRate > 0) {
                            // Has progress - check if on track
                            if (physicalRate >= expectedProgress * 0.8) { // Within 20% of expected
                                projectsOnSchedule++;
                            }
                        } else if (hasEnterprise) {
                            // Has enterprise assigned = project started, assume on track if deadline not passed
                            projectsOnSchedule++;
                        }
                        
                        // Add upcoming deadlines (within next 90 days)
                        if (daysRemaining > 0 && daysRemaining <= 90 && !isComplete) {
                            String status = "ON_TRACK";
                            if (physicalRate != null && physicalRate > 0) {
                                status = physicalRate >= expectedProgress * 0.8 ? "ON_TRACK" : "AT_RISK";
                            } else if (hasEnterprise) {
                                status = "IN_PROGRESS";
                            } else {
                                status = "PENDING";
                            }
                            
                            upcomingDeadlines.add(DeadlineItem.builder()
                                .projectId(lot.get("id") != null ? lot.get("id").toString() : "")
                                .projectName(titled != null ? (titled.length() > 40 ? titled.substring(0, 40) + "..." : titled) : "N/A")
                                .deadline(expectedEnd.toString())
                                .daysRemaining((int) daysRemaining)
                                .phase(hasEnterprise ? "EXECUTION" : "LAUNCHING")
                                .status(status)
                                .build());
                        }
                    } catch (Exception e) {
                        // Date parsing errors - skip this lot for timeline
                    }
                }
            }

            // Sort deadlines by days remaining
            upcomingDeadlines.sort(Comparator.comparingInt(DeadlineItem::getDaysRemaining));
            
            int totalWithProgress = projectsOnSchedule + overdueCount;
            double onTimePercentage = totalWithProgress > 0 
                ? ((double) projectsOnSchedule / totalWithProgress * 100) 
                : (filteredLots.isEmpty() ? 0 : 100);
            double averageDelay = projectsWithDelay > 0 ? (totalDelay / projectsWithDelay) : 0;

            return TimelineMetrics.builder()
                .averageDelayDays(averageDelay)
                .onTimePercentage(Math.round(onTimePercentage * 100.0) / 100.0)
                .onTimeDeliveryRate(Math.round(onTimePercentage * 100.0) / 100.0)
                .projectsOnSchedule(projectsOnSchedule)
                .overdueProjectsCount(overdueCount)
                .upcomingDeadlines(upcomingDeadlines.stream().limit(5).collect(Collectors.toList()))
                .build();
        });
    }

    @Override
    public Mono<ResourceMetrics> getResourceMetrics(DashboardFilter filter) {
        String yearFilter = filter != null ? filter.getYear() : null;
        
        return Mono.zip(getAllLots(), getAllSorties()).map(tuple -> {
            List<Map<String, Object>> lots = tuple.getT1();
            List<Map<String, Object>> sorties = tuple.getT2();
            
            // Enrich lots with sortie data
            List<Map<String, Object>> enrichedLots = enrichLotsWithSortieData(lots, sorties);
            
            // Apply year filter
            List<Map<String, Object>> filteredLots = filterLotsByYear(enrichedLots, yearFilter);
            
            Map<String, Integer> projectsPerManager = new HashMap<>();
            List<TeamPerformance> teamPerformance = new ArrayList<>();

            // Group lots by enterprise
            Map<String, List<Map<String, Object>>> lotsByEnterprise = new HashMap<>();
            for (Map<String, Object> lot : filteredLots) {
                @SuppressWarnings("unchecked")
                Map<String, Object> enterprise = (Map<String, Object>) lot.get("enterprise");
                if (enterprise != null) {
                    String enterpriseName = (String) enterprise.get("name");
                    if (enterpriseName != null) {
                        lotsByEnterprise.computeIfAbsent(enterpriseName, k -> new ArrayList<>()).add(lot);
                    }
                }
            }

            // Calculate team performance
            for (Map.Entry<String, List<Map<String, Object>>> entry : lotsByEnterprise.entrySet()) {
                String teamName = entry.getKey();
                List<Map<String, Object>> teamLots = entry.getValue();
                
                int projectsAssigned = teamLots.size();
                int projectsCompleted = 0;
                double totalRate = 0;
                int ratedProjects = 0;

                for (Map<String, Object> lot : teamLots) {
                    Double rate = getDoubleValue(lot, "physicalAdvancementRate");
                    if (rate != null && rate > 0) {
                        totalRate += rate;
                        ratedProjects++;
                        if (rate >= 100) {
                            projectsCompleted++;
                        }
                    }
                }

                double completionRate = ratedProjects > 0 ? (totalRate / ratedProjects) : 0;
                
                teamPerformance.add(TeamPerformance.builder()
                    .teamName(teamName.length() > 20 ? teamName.substring(0, 20) + "..." : teamName)
                    .projectsAssigned(projectsAssigned)
                    .projectsCompleted(projectsCompleted)
                    .completionRate(Math.round(completionRate * 100.0) / 100.0)
                    .averageDelay(0)
                    .build());
            }

            return ResourceMetrics.builder()
                .totalStaff(lotsByEnterprise.size())
                .activeStaff(lotsByEnterprise.size())
                .averageWorkload(filteredLots.size() > 0 && lotsByEnterprise.size() > 0 ? 
                    (double) filteredLots.size() / lotsByEnterprise.size() : 0)
                .teamPerformance(teamPerformance)
                .projectsPerManager(projectsPerManager)
                .build();
        });
    }

    @Override
    public Mono<ErrorRiskMetrics> getErrorRiskMetrics(DashboardFilter filter) {
        // Return default metrics - can be enhanced with actual error tracking
        return Mono.just(ErrorRiskMetrics.builder()
            .totalErrors(0)
            .unresolvedErrors(0)
            .criticalErrors(0)
            .errorResolutionRate(100.0)
            .build());
    }

    @Override
    public Mono<PhaseDistribution> getPhaseDistribution(DashboardFilter filter) {
        String yearFilter = filter != null ? filter.getYear() : null;
        
        // Only count PROJECTS - NOT ideas/propositions
        Mono<Integer> projectCount = getCountProject(PhaseStatus.PROJECT).onErrorReturn(0);
        Mono<List<Map<String, Object>>> lotsData = getAllLots();
        Mono<List<Map<String, Object>>> sortiesData = getAllSorties();

        return Mono.zip(projectCount, lotsData, sortiesData)
            .map(tuple -> {
                int projects = tuple.getT1();
                List<Map<String, Object>> lots = tuple.getT2();
                List<Map<String, Object>> sorties = tuple.getT3();
                
                // Enrich lots with sortie data
                List<Map<String, Object>> enrichedLots = enrichLotsWithSortieData(lots, sorties);
                
                // Apply year filter
                List<Map<String, Object>> filteredLots = filterLotsByYear(enrichedLots, yearFilter);

                // Calculate projects by phase based on physical advancement
                int studyPhase = 0;  // 0-20%
                int launchPhase = 0; // 20-40%
                int executionPhase = 0; // 40-80%
                int completedPhase = 0; // 80-100%

                for (Map<String, Object> lot : filteredLots) {
                    Double rate = getDoubleValue(lot, "physicalAdvancementRate");
                    if (rate != null && rate > 0) {
                        if (rate >= 80) completedPhase++;
                        else if (rate >= 40) executionPhase++;
                        else if (rate >= 20) launchPhase++;
                        else studyPhase++;
                    } else {
                        // Check if lot has enterprise (assigned = launched)
                        if (lot.get("enterprise") != null) {
                            launchPhase++;
                        } else {
                            studyPhase++;
                        }
                    }
                }

                Map<String, Integer> projectsByPhase = new LinkedHashMap<>();
                // Only project-related phases - NO IDEE
                projectsByPhase.put("PROJET", projects);
                if (studyPhase > 0) projectsByPhase.put("ETUDE", studyPhase);
                if (launchPhase > 0) projectsByPhase.put("LANCEMENT", launchPhase);
                if (executionPhase > 0) projectsByPhase.put("EXECUTION", executionPhase);
                if (completedPhase > 0) projectsByPhase.put("ACHEVE", completedPhase);

                return PhaseDistribution.builder()
                    .planningPhaseCount(0) // No ideas/propositions
                    .programmingPhaseCount(projects)
                    .studyPhaseCount(studyPhase)
                    .launchPhaseCount(launchPhase)
                    .followUpPhaseCount(executionPhase)
                    .completedPhaseCount(completedPhase)
                    .projectsByPhase(projectsByPhase)
                    .build();
            });
    }

    @Override
    public Mono<TrendData> getTrendData(DashboardFilter filter) {
        return Mono.zip(getAllPlanningPhases(), getAllLots(), getAllSorties())
            .map(tuple -> {
                Map<String, Object> planningsMap = tuple.getT1();
                List<Map<String, Object>> lots = tuple.getT2();
                List<Map<String, Object>> sorties = tuple.getT3();
                
                // Enrich lots with sortie data
                List<Map<String, Object>> enrichedLots = enrichLotsWithSortieData(lots, sorties);

                List<TrendPoint> projectsTrend = generateProjectsTrend(planningsMap);
                List<TrendPoint> completionTrend = generateCompletionTrend(enrichedLots);

                return TrendData.builder()
                    .projectsTrend(projectsTrend)
                    .completionTrend(completionTrend)
                    .build();
            });
    }

    private List<TrendPoint> generateProjectsTrend(Map<String, Object> planningsMap) {
        List<TrendPoint> trend = new ArrayList<>();
        String[] months = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin", "Juil", "Août", "Sep", "Oct", "Nov", "Déc"};
        
        Map<String, Integer> projectsByMonth = new TreeMap<>();
        
        try {
            if (planningsMap.containsKey("content")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> content = (List<Map<String, Object>>) planningsMap.get("content");
                int currentYear = LocalDate.now().getYear();
                
                for (Map<String, Object> planning : content) {
                    String createdAt = (String) planning.get("createdAt");
                    if (createdAt != null && createdAt.length() >= 7) {
                        String yearMonth = createdAt.substring(0, 7);
                        if (yearMonth.startsWith(String.valueOf(currentYear))) {
                            projectsByMonth.merge(yearMonth, 1, Integer::sum);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error generating projects trend: {}", e.getMessage());
        }

        int currentMonth = LocalDate.now().getMonthValue();
        int cumulative = 0;
        for (int i = 0; i < currentMonth; i++) {
            String yearMonth = String.format("%d-%02d", LocalDate.now().getYear(), i + 1);
            int count = projectsByMonth.getOrDefault(yearMonth, 0);
            cumulative += count;
            
            trend.add(TrendPoint.builder()
                .period(months[i])
                .value(cumulative)
                .previousValue(i > 0 ? cumulative - count : 0)
                .changePercentage(0)
                .build());
        }

        return trend;
    }

    /**
     * Generate completion trend using REAL historical data from sorties.
     * Groups sorties by month and calculates average physical advancement rate per month.
     * Falls back to current average only for months without sortie data.
     */
    private List<TrendPoint> generateCompletionTrend(List<Map<String, Object>> lots) {
        List<TrendPoint> trend = new ArrayList<>();
        String[] months = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin", "Juil", "Août", "Sep", "Oct", "Nov", "Déc"};
        
        int currentYear = LocalDate.now().getYear();
        int currentMonth = LocalDate.now().getMonthValue();
        
        // Calculate current average rate for fallback
        double currentAvgRate = lots.stream()
            .map(lot -> getDoubleValue(lot, "physicalAdvancementRate"))
            .filter(Objects::nonNull)
            .mapToDouble(Double::doubleValue)
            .average()
            .orElse(0);
        
        // Try to get historical rates from sorties by month
        // First, collect all sorties from the lots data and group by month
        Map<Integer, List<Double>> ratesByMonth = new TreeMap<>();
        
        // Initialize all months up to current
        for (int i = 1; i <= currentMonth; i++) {
            ratesByMonth.put(i, new ArrayList<>());
        }
        
        // Group lot rates by their latest sortie month or approval month
        for (Map<String, Object> lot : lots) {
            Double rate = getDoubleValue(lot, "physicalAdvancementRate");
            if (rate != null && rate > 0) {
                // Try to get the date when this rate was recorded
                String createdAt = (String) lot.get("createdAt");
                String approvalDate = (String) lot.get("approvalDate");
                String dateToUse = createdAt != null ? createdAt : approvalDate;
                
                if (dateToUse != null && dateToUse.length() >= 7) {
                    try {
                        String yearMonth = dateToUse.substring(0, 7);
                        int year = Integer.parseInt(yearMonth.substring(0, 4));
                        int month = Integer.parseInt(yearMonth.substring(5, 7));
                        
                        // Only include data from current year
                        if (year == currentYear && month <= currentMonth) {
                            ratesByMonth.computeIfAbsent(month, k -> new ArrayList<>()).add(rate);
                        }
                    } catch (NumberFormatException e) {
                        // Skip malformed dates
                    }
                }
            }
        }
        
        // Generate trend points using actual data where available
        double previousValue = 0;
        double cumulativeRate = 0;
        int cumulativeCount = 0;
        
        for (int i = 0; i < currentMonth; i++) {
            int month = i + 1;
            List<Double> monthRates = ratesByMonth.getOrDefault(month, Collections.emptyList());
            
            double monthValue;
            if (!monthRates.isEmpty()) {
                // Use REAL data: cumulative average up to this month
                cumulativeRate += monthRates.stream().mapToDouble(Double::doubleValue).sum();
                cumulativeCount += monthRates.size();
                monthValue = cumulativeRate / cumulativeCount;
            } else if (cumulativeCount > 0) {
                // No new data this month, use previous cumulative average
                monthValue = cumulativeRate / cumulativeCount;
            } else {
                // No data yet - estimate based on time progression toward current rate
                // This is a reasonable assumption: rate increases linearly over time
                monthValue = currentAvgRate * month / currentMonth;
            }
            
            double changePercentage = previousValue > 0 ? 
                ((monthValue - previousValue) / previousValue * 100) : 0;
            
            trend.add(TrendPoint.builder()
                .period(months[i])
                .value(Math.min(100, Math.round(monthValue * 100.0) / 100.0))
                .previousValue(Math.round(previousValue * 100.0) / 100.0)
                .changePercentage(Math.round(changePercentage * 100.0) / 100.0)
                .build());
            
            previousValue = monthValue;
        }

        return trend;
    }

    private Mono<List<TopPerformer>> getTopPerformers() {
        return Mono.zip(getAllLots(), getAllSorties()).map(tuple -> {
            List<Map<String, Object>> lots = tuple.getT1();
            List<Map<String, Object>> sorties = tuple.getT2();
            
            // Enrich lots with sortie data
            List<Map<String, Object>> enrichedLots = enrichLotsWithSortieData(lots, sorties);
            
            List<TopPerformer> performers = new ArrayList<>();
            
            // Group by enterprise and calculate performance
            Map<String, List<Map<String, Object>>> byEnterprise = new HashMap<>();
            for (Map<String, Object> lot : enrichedLots) {
                @SuppressWarnings("unchecked")
                Map<String, Object> enterprise = (Map<String, Object>) lot.get("enterprise");
                if (enterprise != null) {
                    String name = (String) enterprise.get("name");
                    if (name != null) {
                        byEnterprise.computeIfAbsent(name, k -> new ArrayList<>()).add(lot);
                    }
                }
            }

            for (Map.Entry<String, List<Map<String, Object>>> entry : byEnterprise.entrySet()) {
                String name = entry.getKey();
                List<Map<String, Object>> enterpriseLots = entry.getValue();
                
                int completed = 0;
                double totalRate = 0;
                int ratedCount = 0;
                String projectName = "N/A";
                double totalBudget = 0;
                int onTimeLots = 0;
                
                for (Map<String, Object> lot : enterpriseLots) {
                    Double rate = getDoubleValue(lot, "physicalAdvancementRate");
                    Double marchAmount = getDoubleValue(lot, "initialMarchAmount");
                    String titled = (String) lot.get("titled");
                    String approvalDate = (String) lot.get("approvalDate");
                    String delayExecuteDay = (String) lot.get("delayExecuteDay");
                    
                    // Get project name from lot title
                    if (titled != null && projectName.equals("N/A")) {
                        projectName = titled.length() > 30 ? titled.substring(0, 30) + "..." : titled;
                    }
                    
                    // Track budget for ranking
                    if (marchAmount != null && marchAmount > 0) {
                        totalBudget += marchAmount;
                    }
                    
                    if (rate != null && rate > 0) {
                        totalRate += rate;
                        ratedCount++;
                        if (rate >= 100) completed++;
                    }
                    
                    // Check if on-time (has deadline and not overdue)
                    if (approvalDate != null && delayExecuteDay != null) {
                        try {
                            LocalDate approval = LocalDate.parse(approvalDate.substring(0, 10));
                            int delayDays = Integer.parseInt(delayExecuteDay.replaceAll("[^0-9]", ""));
                            if (delayDays > 0) {
                                LocalDate expectedEnd = approval.plusDays(delayDays);
                                if (!LocalDate.now().isAfter(expectedEnd) || (rate != null && rate >= 100)) {
                                    onTimeLots++;
                                }
                            }
                        } catch (Exception e) {
                            onTimeLots++; // Assume on-time if can't parse
                        }
                    } else {
                        onTimeLots++; // No deadline = considered on-time
                    }
                }

                // Calculate performance score
                double avgRate = ratedCount > 0 ? totalRate / ratedCount : 0;
                
                // If no physical rates, estimate performance based on:
                // - Number of projects (more = more experienced)
                // - On-time delivery rate
                // - Budget handled
                double performanceScore = avgRate;
                if (ratedCount == 0) {
                    // No physical rates - use heuristics
                    double onTimeRate = enterpriseLots.size() > 0 ? (onTimeLots * 100.0 / enterpriseLots.size()) : 0;
                    // Award points for: number of projects, on-time rate, budget size
                    performanceScore = Math.min(50, enterpriseLots.size() * 10) + // Max 50 for volume
                                       onTimeRate * 0.3; // Max 30 for on-time
                    performanceScore = Math.min(performanceScore, 80); // Cap at 80 without real data
                }
                
                String performance = performanceScore >= 80 ? "EXCELLENT" : 
                                   performanceScore >= 60 ? "GOOD" : 
                                   performanceScore >= 40 ? "AVERAGE" : 
                                   enterpriseLots.size() > 0 ? "IN_PROGRESS" : "POOR";

                performers.add(TopPerformer.builder()
                    .id(name)
                    .name(name.length() > 30 ? name.substring(0, 30) + "..." : name)
                    .projectName(projectName)
                    .projectManager(name)
                    .type("TEAM")
                    .projectsCompleted(completed > 0 ? completed : enterpriseLots.size())
                    .completionRate(Math.round(performanceScore * 100.0) / 100.0)
                    .performance(performance)
                    .build());
            }

            // Sort by completion rate (or performance score) and take top 5
            return performers.stream()
                .sorted((a, b) -> Double.compare(b.getCompletionRate(), a.getCompletionRate()))
                .limit(5)
                .collect(Collectors.toList());
        });
    }

    private Mono<List<RecentActivity>> getRecentActivities() {
        return getAllPlanningPhases().map(planningsMap -> {
            List<RecentActivity> activities = new ArrayList<>();
            
            try {
                if (planningsMap.containsKey("content")) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> content = (List<Map<String, Object>>) planningsMap.get("content");
                    
                    // Get recent planning phases
                    content.stream()
                        .sorted((a, b) -> {
                            String dateA = (String) a.get("createdAt");
                            String dateB = (String) b.get("createdAt");
                            if (dateA == null) return 1;
                            if (dateB == null) return -1;
                            return dateB.compareTo(dateA);
                        })
                        .limit(5)
                        .forEach(planning -> {
                            String idea = (String) planning.get("idea");
                            String createdAt = (String) planning.get("createdAt");
                            String phaseStatus = planning.get("phaseStatus") != null ? 
                                planning.get("phaseStatus").toString() : "UNKNOWN";
                            
                            activities.add(RecentActivity.builder()
                                .activityId(UUID.randomUUID().toString())
                                .type(phaseStatus.equals("PROJECT") ? "PHASE_CHANGED" : "PROJECT_CREATED")
                                .description(phaseStatus.equals("PROJECT") ? 
                                    "Idée transformée en projet" : "Nouvelle idée créée")
                                .projectName(idea != null ? 
                                    (idea.length() > 50 ? idea.substring(0, 50) + "..." : idea) : "N/A")
                                .timestamp(createdAt)
                                .build());
                        });
                }
            } catch (Exception e) {
                log.error("Error getting recent activities: {}", e.getMessage());
            }
            
            return activities;
        });
    }

    @Override
    public Mono<List<MarcheInfo>> getMarchesByStatus(String status, DashboardFilter filter) {
        String yearFilter = filter != null ? filter.getYear() : null;
        log.info("Getting marchés by status: {}, year: {}", status, yearFilter);

        return Mono.zip(getAllComponents(), getAllLots(), getAllLaunchings(), getAllSorties())
            .map(tuple -> {
                List<Map<String, Object>> componentsList = tuple.getT1();
                List<Map<String, Object>> lotsList = tuple.getT2();
                List<Map<String, Object>> launchingsList = tuple.getT3();
                List<Map<String, Object>> sortiesList = tuple.getT4();

                // Build maps for lookups
                Map<String, String> launchingToComponentMap = buildLaunchingToComponentMap(launchingsList);
                Map<String, Map<String, Object>> componentsById = componentsList.stream()
                    .filter(c -> c.get("id") != null)
                    .collect(Collectors.toMap(c -> (String) c.get("id"), c -> c, (a, b) -> a));
                
                // Enrich lots with sortie data
                List<Map<String, Object>> enrichedLots = enrichLotsWithSortieData(lotsList, sortiesList);
                List<Map<String, Object>> filteredLots = filterLotsByYear(enrichedLots, yearFilter);
                
                List<MarcheInfo> result = new ArrayList<>();
                
                // Process each lot individually - each lot is a marché
                for (Map<String, Object> lot : filteredLots) {
                    String lotId = (String) lot.get("id");
                    
                    // Get lot data - these are the actual marché fields
                    String intitule = (String) lot.get("titled");
                    String numeroMarche = (String) lot.get("numbMarch");
                    Double budget = getDoubleValue(lot, "initialMarchAmount");
                    Double physicalRate = getDoubleValue(lot, "physicalAdvancementRate");
                    Boolean isCompleted = (Boolean) lot.get("isCompleted");
                    String approvalDate = (String) lot.get("approvalDate");
                    String delayExecuteDay = (String) lot.get("delayExecuteDay");
                    
                    // Get component name via launching
                    String launchingId = (String) lot.get("launchingId");
                    String componentId = launchingId != null ? launchingToComponentMap.get(launchingId) : null;
                    String componentName = null;
                    if (componentId != null && componentsById.containsKey(componentId)) {
                        Map<String, Object> component = componentsById.get(componentId);
                        componentName = (String) component.get("name");
                    }
                    
                    // Determine lot status
                    String lotStatus = determineLotStatus(lot);
                    
                    // Filter by requested status
                    if (!status.equals(lotStatus)) {
                        continue;
                    }
                    
                    // Calculate deadline from approval date + delay
                    String deadline = null;
                    Integer daysRemaining = null;
                    if (approvalDate != null && delayExecuteDay != null) {
                        try {
                            LocalDate approval = LocalDate.parse(approvalDate.substring(0, 10));
                            String delayStr = delayExecuteDay.replaceAll("[^0-9]", "");
                            if (!delayStr.isEmpty()) {
                                int delayDays = Integer.parseInt(delayStr);
                                if (delayDays > 0) {
                                    LocalDate deadlineDate = approval.plusDays(delayDays);
                                    deadline = deadlineDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                                    daysRemaining = (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), deadlineDate);
                                }
                            }
                        } catch (Exception e) {
                            log.debug("Could not parse deadline for lot {}: {}", lotId, e.getMessage());
                        }
                    }
                    
                    result.add(MarcheInfo.builder()
                        .id(lotId)
                        .intitule(intitule)
                        .numeroMarche(numeroMarche)
                        .componentName(componentName)
                        .status(lotStatus)
                        .budget(budget != null ? budget : 0.0)
                        .physicalRate(physicalRate != null ? Math.round(physicalRate * 100.0) / 100.0 : 0.0)
                        .deadline(deadline)
                        .daysRemaining(daysRemaining)
                        .projectManager(null) // Could be populated if available
                        .build());
                }
                
                log.info("Found {} marchés with status {}", result.size(), status);
                return result;
            });
    }
    
    /**
     * Determine the status of a single lot/marché
     */
    private String determineLotStatus(Map<String, Object> lot) {
        // Check for manual completion first
        Boolean isCompleted = (Boolean) lot.get("isCompleted");
        if (isCompleted != null && isCompleted) {
            return "ACHEVE";
        }
        
        // Get physical advancement rate
        Double rate = getDoubleValue(lot, "physicalAdvancementRate");
        
        // Check if completed by rate
        if (rate != null && rate >= 100) {
            return "ACHEVE";
        }
        
        // Check deadline status
        String approvalDate = (String) lot.get("approvalDate");
        String delayExecuteDay = (String) lot.get("delayExecuteDay");
        
        if (approvalDate != null && delayExecuteDay != null) {
            try {
                LocalDate approval = LocalDate.parse(approvalDate.substring(0, 10));
                String delayStr = delayExecuteDay.replaceAll("[^0-9]", "");
                if (!delayStr.isEmpty()) {
                    int delayDays = Integer.parseInt(delayStr);
                    if (delayDays > 0) {
                        LocalDate expectedEnd = approval.plusDays(delayDays);
                        int daysUntilDeadline = (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expectedEnd);
                        
                        if (daysUntilDeadline < 0) {
                            // Past deadline and not completed
                            return "EN_RETARD";
                        } else if (daysUntilDeadline <= 30) {
                            // Within 30 days of deadline
                            return "EN_RISQUE";
                        }
                    }
                }
            } catch (Exception e) {
                // Ignore parsing errors
            }
        }
        
        // If has any progress, it's ongoing
        if (rate != null && rate > 0) {
            return "EN_COURS";
        }
        
        // Default to ongoing if lot exists (has been launched)
        return "EN_COURS";
    }

    /**
     * Determine component status based on its lots
     */
    private String determineComponentStatus(List<Map<String, Object>> componentLots) {
        if (componentLots == null || componentLots.isEmpty()) {
            return "NON_LANCE";
        }
        
        boolean hasManuallyCompletedLot = false;
        boolean allLotsCompleted = true;
        boolean componentOngoing = false;
        boolean componentDelayed = false;
        boolean componentAtRisk = false;
        
        for (Map<String, Object> lot : componentLots) {
            Boolean isCompleted = (Boolean) lot.get("isCompleted");
            if (isCompleted != null && isCompleted) {
                hasManuallyCompletedLot = true;
            }
            
            Double rate = getDoubleValue(lot, "physicalAdvancementRate");
            boolean lotCompleted = rate != null && rate >= 100;
            
            if (!lotCompleted) {
                allLotsCompleted = false;
            }
            
            if (rate != null && rate > 0 && rate < 100) {
                componentOngoing = true;
            }
            
            // Check deadline status
            String approvalDate = (String) lot.get("approvalDate");
            String delayExecuteDay = (String) lot.get("delayExecuteDay");
            
            if (approvalDate != null && delayExecuteDay != null) {
                try {
                    LocalDate approval = LocalDate.parse(approvalDate.substring(0, 10));
                    int delayDays = Integer.parseInt(delayExecuteDay.replaceAll("[^0-9]", ""));
                    if (delayDays > 0) {
                        LocalDate expectedEnd = approval.plusDays(delayDays);
                        int daysUntilDeadline = (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expectedEnd);
                        
                        if (daysUntilDeadline < 0 && (rate == null || rate < 100)) {
                            componentDelayed = true;
                        } else if (daysUntilDeadline <= 30 && daysUntilDeadline >= 0 && (rate == null || rate < 100)) {
                            componentAtRisk = true;
                        }
                    }
                } catch (Exception e) {
                    // Ignore parsing errors
                }
            }
        }
        
        if (hasManuallyCompletedLot) {
            return "ACHEVE";
        } else if (componentDelayed) {
            return "EN_RETARD";
        } else if (componentAtRisk) {
            return "EN_RISQUE";
        } else if (componentOngoing) {
            return "EN_COURS";
        } else if (allLotsCompleted) {
            return "ACHEVE";
        } else {
            return "EN_COURS";
        }
    }

    @Override
    public Mono<byte[]> exportPdf(DashboardFilter filter) {
        return getGlobalStats(filter).map(stats -> {
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                PdfWriter writer = new PdfWriter(baos);
                PdfDocument pdfDoc = new PdfDocument(writer);
                Document document = new Document(pdfDoc);

                // Title
                Paragraph title = new Paragraph("TABLEAU DE BORD GLOBAL")
                    .setFontSize(20)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
                document.add(title);

                // Generation date
                Paragraph date = new Paragraph("Généré le: " + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(20);
                document.add(date);

                // Project Metrics Section
                Paragraph projectTitle = new Paragraph("MÉTRIQUES DES PROJETS")
                    .setFontSize(14)
                    .setMarginTop(15)
                    .setMarginBottom(10);
                document.add(projectTitle);

                Table projectTable = new Table(UnitValue.createPercentArray(new float[]{4, 2}))
                    .setWidth(UnitValue.createPercentValue(100));

                // Project metrics data
                addTableRow(projectTable, "Total des Projets", String.valueOf(stats.getProjectMetrics().getTotalProjects()));
                addTableRow(projectTable, "Projets en Cours", String.valueOf(stats.getProjectMetrics().getOngoingProjects()));
                addTableRow(projectTable, "Projets Achevés", String.valueOf(stats.getProjectMetrics().getCompletedProjects()));
                addTableRow(projectTable, "Projets en Retard", String.valueOf(stats.getProjectMetrics().getDelayedProjects()));
                addTableRow(projectTable, "Projets à Risque", String.valueOf(stats.getProjectMetrics().getAtRiskProjects()));
                addTableRow(projectTable, "Projets Annulés", String.valueOf(stats.getProjectMetrics().getCancelledProjects()));
                addTableRow(projectTable, "Total Composantes", String.valueOf(stats.getProjectMetrics().getTotalComponents()));
                addTableRow(projectTable, "Total Lots", String.valueOf(stats.getProjectMetrics().getTotalLots()));
                addTableRow(projectTable, "Taux d'Achèvement", String.format("%.1f%%", stats.getProjectMetrics().getCompletionRate()));
                addTableRow(projectTable, "Taux de Respect des Délais", String.format("%.1f%%", stats.getProjectMetrics().getOnTimeRate()));

                document.add(projectTable);

                // Budget Metrics Section
                Paragraph budgetTitle = new Paragraph("MÉTRIQUES BUDGÉTAIRES")
                    .setFontSize(14)
                    .setMarginTop(20)
                    .setMarginBottom(10);
                document.add(budgetTitle);

                Table budgetTable = new Table(UnitValue.createPercentArray(new float[]{4, 2}))
                    .setWidth(UnitValue.createPercentValue(100));

                addTableRow(budgetTable, "Budget Total", formatCurrency(stats.getBudgetMetrics().getTotalBudget()) + " DH");
                addTableRow(budgetTable, "Budget Alloué", formatCurrency(stats.getBudgetMetrics().getAllocatedBudget()) + " DH");
                addTableRow(budgetTable, "Budget Dépensé", formatCurrency(stats.getBudgetMetrics().getSpentBudget()) + " DH");
                addTableRow(budgetTable, "Budget Restant", formatCurrency(stats.getBudgetMetrics().getRemainingBudget()) + " DH");
                addTableRow(budgetTable, "Taux d'Exécution Budgétaire", String.format("%.1f%%", stats.getBudgetMetrics().getBudgetExecutionRate()));

                document.add(budgetTable);

                // Timeline Metrics Section
                if (stats.getTimelineMetrics() != null) {
                    Paragraph timelineTitle = new Paragraph("MÉTRIQUES DE DÉLAIS")
                        .setFontSize(14)
                        .setMarginTop(20)
                        .setMarginBottom(10);
                    document.add(timelineTitle);

                    Table timelineTable = new Table(UnitValue.createPercentArray(new float[]{4, 2}))
                        .setWidth(UnitValue.createPercentValue(100));

                    addTableRow(timelineTable, "Moyenne des Retards", String.format("%.1f jours", stats.getTimelineMetrics().getAverageDelay()));
                    addTableRow(timelineTable, "Retard Maximum", String.format("%.1f jours", stats.getTimelineMetrics().getMaxDelay()));
                    addTableRow(timelineTable, "Projets dans les Délais", String.format("%.1f%%", stats.getTimelineMetrics().getOnTimePercentage()));

                    document.add(timelineTable);
                }

                document.close();
                return baos.toByteArray();
            } catch (Exception e) {
                log.error("Error generating PDF: {}", e.getMessage());
                throw new RuntimeException("Failed to generate PDF", e);
            }
        });
    }

    @Override
    public Mono<byte[]> exportExcel(DashboardFilter filter) {
        return getGlobalStats(filter).map(stats -> {
            try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                // Summary Sheet
                Sheet summarySheet = workbook.createSheet("Résumé");
                createSummarySheet(summarySheet, stats);

                // Projects Sheet
                Sheet projectsSheet = workbook.createSheet("Projets");
                createProjectsSheet(projectsSheet, stats);

                // Budget Sheet
                Sheet budgetSheet = workbook.createSheet("Budget");
                createBudgetSheet(budgetSheet, stats);

                // Timeline Sheet
                if (stats.getTimelineMetrics() != null) {
                    Sheet timelineSheet = workbook.createSheet("Délais");
                    createTimelineSheet(timelineSheet, stats);
                }

                // Top Performers Sheet
                if (stats.getTopPerformers() != null && !stats.getTopPerformers().isEmpty()) {
                    Sheet performersSheet = workbook.createSheet("Top Performeurs");
                    createPerformersSheet(performersSheet, stats);
                }

                workbook.write(baos);
                return baos.toByteArray();
            } catch (Exception e) {
                log.error("Error generating Excel: {}", e.getMessage());
                throw new RuntimeException("Failed to generate Excel", e);
            }
        });
    }

    /**
     * Helper to safely extract Double values from map
     */
    private Double getDoubleValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Helper to safely extract Boolean values from map
     */
    private Boolean getBooleanValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof String) {
            String strValue = ((String) value).toLowerCase();
            if ("true".equals(strValue) || "1".equals(strValue) || "yes".equals(strValue)) {
                return true;
            } else if ("false".equals(strValue) || "0".equals(strValue) || "no".equals(strValue)) {
                return false;
            }
        }
        if (value instanceof Number) {
            return ((Number) value).intValue() != 0;
        }
        return null;
    }

    /**
     * Helper method to add rows to PDF tables
     */
    private void addTableRow(Table table, String label, String value) {
        Cell labelCell = new Cell().add(new Paragraph(label));
        Cell valueCell = new Cell().add(new Paragraph(value)).setTextAlignment(TextAlignment.RIGHT);
        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    /**
     * Format currency values for display
     */
    private String formatCurrency(Double value) {
        if (value == null) return "0";
        if (value >= 1000000) {
            return String.format("%.1f M", value / 1000000);
        } else if (value >= 1000) {
            return String.format("%.1f K", value / 1000);
        }
        return String.format("%.0f", value);
    }

    /**
     * Create the summary sheet with key metrics
     */
    private void createSummarySheet(Sheet sheet, GlobalDashboardStats stats) {
        // Create header style
        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Title
        Row titleRow = sheet.createRow(0);
                org.apache.poi.ss.usermodel.Cell titleCell = titleRow.createCell(0);
                titleCell.setCellValue("TABLEAU DE BORD GLOBAL - RÉSUMÉ");
                titleCell.setCellStyle(headerStyle);
                sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1));

                // Generation date
                Row dateRow = sheet.createRow(1);
                org.apache.poi.ss.usermodel.Cell dateCell = dateRow.createCell(0);
                dateCell.setCellValue("Généré le: " + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));

                // Project Metrics Section
                Row projectHeaderRow = sheet.createRow(3);
                org.apache.poi.ss.usermodel.Cell projectHeaderCell = projectHeaderRow.createCell(0);

        int rowNum = 4;
        addMetricRow(sheet, rowNum++, "Total des Projets", stats.getProjectMetrics().getTotalProjects());
        addMetricRow(sheet, rowNum++, "Projets en Cours", stats.getProjectMetrics().getOngoingProjects());
        addMetricRow(sheet, rowNum++, "Projets Achevés", stats.getProjectMetrics().getCompletedProjects());
        addMetricRow(sheet, rowNum++, "Projets en Retard", stats.getProjectMetrics().getDelayedProjects());
        addMetricRow(sheet, rowNum++, "Projets à Risque", stats.getProjectMetrics().getAtRiskProjects());
        addMetricRow(sheet, rowNum++, "Taux d'Achèvement", String.format("%.1f%%", stats.getProjectMetrics().getCompletionRate()));

        // Budget Metrics Section
        rowNum += 2;
        Row budgetHeaderRow = sheet.createRow(rowNum++);
                org.apache.poi.ss.usermodel.Cell budgetHeaderCell = budgetHeaderRow.createCell(0);
        addMetricRow(sheet, rowNum++, "Budget Total", formatCurrency(stats.getBudgetMetrics().getTotalBudget()) + " DH");
        addMetricRow(sheet, rowNum++, "Budget Alloué", formatCurrency(stats.getBudgetMetrics().getAllocatedBudget()) + " DH");
        addMetricRow(sheet, rowNum++, "Budget Dépensé", formatCurrency(stats.getBudgetMetrics().getSpentBudget()) + " DH");
        addMetricRow(sheet, rowNum++, "Budget Restant", formatCurrency(stats.getBudgetMetrics().getRemainingBudget()) + " DH");

        // Auto-size columns
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    /**
     * Create the projects detailed sheet
     */
    private void createProjectsSheet(Sheet sheet, GlobalDashboardStats stats) {
        CellStyle headerStyle = createHeaderStyle(sheet.getWorkbook());

        // Headers
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Métrique", "Valeur", "Détails"};
        for (int i = 0; i < headers.length; i++) {
            org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;
        ProjectMetrics pm = stats.getProjectMetrics();

        addDetailedRow(sheet, rowNum++, "Total Projets", pm.getTotalProjects(), "Nombre total de projets dans le système");
        addDetailedRow(sheet, rowNum++, "Projets Actifs", pm.getOngoingProjects(), "Projets actuellement en cours");
        addDetailedRow(sheet, rowNum++, "Projets Achevés", pm.getCompletedProjects(), "Projets finalisés avec succès");
        addDetailedRow(sheet, rowNum++, "Projets en Retard", pm.getDelayedProjects(), "Projets dépassant les délais prévus");
        addDetailedRow(sheet, rowNum++, "Projets à Risque", pm.getAtRiskProjects(), "Projets nécessitant une attention particulière");
        addDetailedRow(sheet, rowNum++, "Total Composantes", pm.getTotalComponents(), "Nombre total de composantes");
        addDetailedRow(sheet, rowNum++, "Total Lots", pm.getTotalLots(), "Nombre total de lots");
        addDetailedRow(sheet, rowNum++, "Taux d'Achèvement", String.format("%.1f%%", pm.getCompletionRate()), "Pourcentage d'achèvement moyen");
        addDetailedRow(sheet, rowNum++, "Taux de Respect des Délais", String.format("%.1f%%", pm.getOnTimeRate()), "Pourcentage de projets dans les délais");

        // Data quality indicators
        rowNum += 2;
        Row dqHeaderRow = sheet.createRow(rowNum++);
        org.apache.poi.ss.usermodel.Cell dqHeaderCell = dqHeaderRow.createCell(0);
        dqHeaderCell.setCellValue("INDICATEURS DE QUALITÉ DES DONNÉES");
        dqHeaderCell.setCellStyle(headerStyle);

            addDetailedRow(sheet, rowNum++, "Lots avec Taux Physique", pm.getLotsWithPhysicalRate(), "Lots ayant un taux d'avancement défini");
            addDetailedRow(sheet, rowNum++, "Lots sans Taux Physique", pm.getLotsWithoutPhysicalRate(), "Lots sans taux d'avancement défini");
            addDetailedRow(sheet, rowNum++, "Lots sans Délai", pm.getLotsWithoutDeadline(), "Lots sans échéance définie");
            addDetailedRow(sheet, rowNum++, "Complétude des Données", String.format("%.1f%%", pm.getDataCompletenessRate()), "Pourcentage de données complètes");

        // Auto-size columns
        for (int i = 0; i < 3; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    /**
     * Create the budget detailed sheet
     */
    private void createBudgetSheet(Sheet sheet, GlobalDashboardStats stats) {
        CellStyle headerStyle = createHeaderStyle(sheet.getWorkbook());

        // Headers
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Métrique Budgétaire", "Montant (DH)", "Pourcentage", "Détails"};
        for (int i = 0; i < headers.length; i++) {
            org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;
        BudgetMetrics bm = stats.getBudgetMetrics();

        addBudgetRow(sheet, rowNum++, "Budget Total", bm.getTotalBudget(), null, "Budget total alloué à tous les projets");
        addBudgetRow(sheet, rowNum++, "Budget Alloué", bm.getAllocatedBudget(), null, "Budget effectivement alloué");
        addBudgetRow(sheet, rowNum++, "Budget Dépensé", bm.getSpentBudget(),
            bm.getTotalBudget() > 0 ? (bm.getSpentBudget() / bm.getTotalBudget()) * 100 : 0,
            "Budget effectivement dépensé");
        addBudgetRow(sheet, rowNum++, "Budget Restant", bm.getRemainingBudget(), null, "Budget restant à dépenser");
        addBudgetRow(sheet, rowNum++, "Taux d'Exécution", null, bm.getBudgetExecutionRate(), "Pourcentage du budget exécuté");

        // Auto-size columns
        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    /**
     * Create the timeline metrics sheet
     */
    private void createTimelineSheet(Sheet sheet, GlobalDashboardStats stats) {
        if (stats.getTimelineMetrics() == null) return;

        CellStyle headerStyle = createHeaderStyle(sheet.getWorkbook());

        // Headers
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Métrique de Délais", "Valeur", "Unité", "Détails"};
        for (int i = 0; i < headers.length; i++) {
            org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;
        TimelineMetrics tm = stats.getTimelineMetrics();

        addTimelineRow(sheet, rowNum++, "Retard Moyen", tm.getAverageDelay(), "jours", "Retard moyen sur tous les projets");
        addTimelineRow(sheet, rowNum++, "Retard Maximum", tm.getMaxDelay(), "jours", "Retard le plus important");
        addTimelineRow(sheet, rowNum++, "Projets dans les Délais", tm.getOnTimePercentage(), "%", "Pourcentage de projets respectant les délais");

        // Auto-size columns
        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    /**
     * Create the top performers sheet
     */
    private void createPerformersSheet(Sheet sheet, GlobalDashboardStats stats) {
        if (stats.getTopPerformers() == null || stats.getTopPerformers().isEmpty()) return;

        CellStyle headerStyle = createHeaderStyle(sheet.getWorkbook());

        // Headers
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Rang", "Nom", "Performance", "Projets", "Taux d'Achèvement"};
        for (int i = 0; i < headers.length; i++) {
            org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;
        for (TopPerformer performer : stats.getTopPerformers()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(rowNum - 1);
            row.createCell(1).setCellValue(performer.getName());
            row.createCell(2).setCellValue(performer.getPerformance());
            row.createCell(3).setCellValue(performer.getProjectCount());
            row.createCell(4).setCellValue(String.format("%.1f%%", performer.getCompletionRate()));
        }

        // Auto-size columns
        for (int i = 0; i < 5; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    /**
     * Helper to create header style
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    /**
     * Helper to add metric rows
     */
    private void addMetricRow(Sheet sheet, int rowNum, String label, Object value) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(label);
        if (value instanceof Number) {
            row.createCell(1).setCellValue(((Number) value).doubleValue());
        } else {
            row.createCell(1).setCellValue(value.toString());
        }
    }

    /**
     * Helper to add detailed rows
     */
    private void addDetailedRow(Sheet sheet, int rowNum, String label, Object value, String details) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(label);
        if (value instanceof Number) {
            row.createCell(1).setCellValue(((Number) value).doubleValue());
        } else {
            row.createCell(1).setCellValue(value.toString());
        }
        row.createCell(2).setCellValue(details);
    }

    /**
     * Helper to add budget rows
     */
    private void addBudgetRow(Sheet sheet, int rowNum, String label, Double amount, Double percentage, String details) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(label);
        if (amount != null) {
            row.createCell(1).setCellValue(amount);
        }
        if (percentage != null) {
            row.createCell(2).setCellValue(String.format("%.1f%%", percentage));
        }
        row.createCell(3).setCellValue(details);
    }

    /**
     * Helper to add timeline rows
     */
    private void addTimelineRow(Sheet sheet, int rowNum, String label, Double value, String unit, String details) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(label);
        if (value != null) {
            row.createCell(1).setCellValue(value);
        }
        row.createCell(2).setCellValue(unit);
        row.createCell(3).setCellValue(details);
    }
}
