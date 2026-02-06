package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetTrendPoint {
    private String month;
    @Builder.Default
    private double allocated = 0.0;
    @Builder.Default
    private double spent = 0.0;
    @Builder.Default
    private double variance = 0.0;
}
