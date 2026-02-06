package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamPerformance {
    private String teamName;
    @Builder.Default
    private int projectsAssigned = 0;
    @Builder.Default
    private int projectsCompleted = 0;
    @Builder.Default
    private double completionRate = 0.0;
    @Builder.Default
    private double averageDelay = 0.0;
}
