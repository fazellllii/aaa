package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * Métriques des Marchés (Lots/Composantes)
 * Toutes les statistiques sont calculées sur la base des Marchés (Lots), pas des Projets
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMetrics {
    // === COUNTS (Marchés-based) ===
    @Builder.Default
    private int totalMarches = 0;  // Total number of Marchés (Lots)
    @Builder.Default
    private int ongoingMarches = 0;  // Marchés in progress (0% < physicalRate < 100%)
    @Builder.Default
    private int completedMarches = 0;  // Marchés completed (physicalRate >= 100%)
    @Builder.Default
    private int delayedMarches = 0;  // Marchés past deadline
    @Builder.Default
    private int atRiskMarches = 0;  // Marchés within 30 days of deadline
    @Builder.Default
    private int cancelledMarches = 0;  // Marchés cancelled or in souffrance
    
    // === PERCENTAGES (new) ===
    @Builder.Default
    private double ongoingPercent = 0.0;  // % of ongoing marchés
    @Builder.Default
    private double completedPercent = 0.0;  // % of completed marchés
    @Builder.Default
    private double delayedPercent = 0.0;  // % of delayed marchés
    @Builder.Default
    private double atRiskPercent = 0.0;  // % of at-risk marchés
    @Builder.Default
    private double cancelledPercent = 0.0;  // % of cancelled marchés
    
    // === RELATED COUNTS ===
    @Builder.Default
    private int totalComponents = 0;
    @Builder.Default
    private int totalLots = 0;
    
    // Backward compatibility - old field names (deprecated, use Marches versions)
    @Builder.Default
    private int totalProjects = 0;
    @Builder.Default
    private int ongoingProjects = 0;
    @Builder.Default
    private int completedProjects = 0;
    @Builder.Default
    private int delayedProjects = 0;
    @Builder.Default
    private int atRiskProjects = 0;
    @Builder.Default
    private int cancelledProjects = 0;
    
    // === RATES ===
    @Builder.Default
    private double completionRate = 0.0;  // Average physical advancement rate across all marchés
    @Builder.Default
    private double onTimeRate = 0.0;  // % of marchés on schedule
    
    // === MONTHLY STATS ===
    @Builder.Default
    private int marchesThisMonth = 0;  // Marchés created this month
    @Builder.Default
    private int projectsThisMonth = 0;  // Backward compatibility
    
    // === DISTRIBUTIONS ===
    @Builder.Default
    private Map<String, Integer> marchesByStatus = new HashMap<>();  // Status distribution
    @Builder.Default
    private Map<String, Integer> marchesByYear = new HashMap<>();  // Year distribution
    @Builder.Default
    private Map<String, Integer> marchesByCommune = new HashMap<>();  // Commune distribution
    
    // Backward compatibility
    @Builder.Default
    private Map<String, Integer> projectsByStatus = new HashMap<>();
    @Builder.Default
    private Map<String, Integer> projectsByYear = new HashMap<>();
    @Builder.Default
    private Map<String, Integer> projectsByCommune = new HashMap<>();
    
    // === DATA QUALITY INDICATORS ===
    @Builder.Default
    private int lotsWithPhysicalRate = 0;  // Number of lots that have physical advancement data
    @Builder.Default
    private int lotsWithoutPhysicalRate = 0;  // Number of lots missing physical advancement data
    @Builder.Default
    private int lotsWithoutDeadline = 0;  // Number of lots missing deadline data
    @Builder.Default
    private double dataCompletenessRate = 0.0;  // Percentage of lots with complete data
}
