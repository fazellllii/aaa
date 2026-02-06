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
public class TrendData {
    @Builder.Default
    private List<TrendPoint> projectsTrend = new ArrayList<>();
    @Builder.Default
    private List<TrendPoint> budgetTrend = new ArrayList<>();
    @Builder.Default
    private List<TrendPoint> completionTrend = new ArrayList<>();
    @Builder.Default
    private List<TrendPoint> errorsTrend = new ArrayList<>();
}
