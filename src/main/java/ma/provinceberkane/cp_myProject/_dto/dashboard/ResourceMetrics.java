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
public class ResourceMetrics {
    @Builder.Default
    private int totalStaff = 0;
    @Builder.Default
    private int activeStaff = 0;
    @Builder.Default
    private Map<String, Integer> staffByRole = new HashMap<>();
    @Builder.Default
    private Map<String, Integer> staffByDepartment = new HashMap<>();
    @Builder.Default
    private double averageWorkload = 0.0;
    @Builder.Default
    private List<TeamPerformance> teamPerformance = new ArrayList<>();
    @Builder.Default
    private Map<String, Integer> projectsPerManager = new HashMap<>();
}
