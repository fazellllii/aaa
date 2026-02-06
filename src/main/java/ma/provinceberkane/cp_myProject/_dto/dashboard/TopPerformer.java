package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopPerformer {
    private String id;
    private String name;
    private String projectName;
    private String projectManager;
    @Builder.Default
    private String type = "PROJECT_MANAGER"; // PROJECT_MANAGER, TEAM, SECTOR
    @Builder.Default
    private int projectsCompleted = 0;
    @Builder.Default
    private double completionRate = 0.0;
    @Builder.Default
    private double averageDelay = 0.0;
    @Builder.Default
    private String performance = "AVERAGE"; // EXCELLENT, GOOD, AVERAGE, POOR

    // Computed methods
    public int getProjectCount() {
        return projectsCompleted;
    }
}
