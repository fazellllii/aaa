package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrendPoint {
    private String period;
    @Builder.Default
    private double value = 0.0;
    @Builder.Default
    private double previousValue = 0.0;
    @Builder.Default
    private double changePercentage = 0.0;
}
