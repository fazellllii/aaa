package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhaseDistribution {
    @Builder.Default
    private int planningPhaseCount = 0;
    @Builder.Default
    private int programmingPhaseCount = 0;
    @Builder.Default
    private int studyPhaseCount = 0;
    @Builder.Default
    private int launchPhaseCount = 0;
    @Builder.Default
    private int followUpPhaseCount = 0;
    @Builder.Default
    private int completedPhaseCount = 0;
    @Builder.Default
    private Map<String, Double> phaseCompletionRates = new HashMap<>();
    @Builder.Default
    private Map<String, Integer> projectsByPhase = new HashMap<>();
}
