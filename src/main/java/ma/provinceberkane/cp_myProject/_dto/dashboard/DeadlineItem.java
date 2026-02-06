package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeadlineItem {
    private String projectId;
    private String projectName;
    private String deadline;
    @Builder.Default
    private int daysRemaining = 0;
    private String phase;
    private String status;
}
