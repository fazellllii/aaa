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
public class TimelineMetrics {
    @Builder.Default
    private double averageDelayDays = 0.0;
    @Builder.Default
    private double onTimePercentage = 0.0;
    @Builder.Default
    private double onTimeDeliveryRate = 0.0;
    @Builder.Default
    private double delayedPercentage = 0.0;
    @Builder.Default
    private int upcomingDeadlinesCount = 0;
    @Builder.Default
    private int overdueProjectsCount = 0;
    @Builder.Default
    private int projectsOnSchedule = 0;
    @Builder.Default
    private List<DeadlineItem> upcomingDeadlines = new ArrayList<>();
    @Builder.Default
    private Map<String, Integer> projectsByMonth = new HashMap<>();
    @Builder.Default
    private double averageProjectDuration = 0.0;
    @Builder.Default
    private Map<String, Double> averageDelayByPhase = new HashMap<>();

    // Computed methods
    public double getAverageDelay() {
        return averageDelayDays;
    }

    public double getMaxDelay() {
        // Return the maximum delay from the phase delays, or 0 if no data
        return averageDelayByPhase.values().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0.0);
    }
}
