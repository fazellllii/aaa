package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardFilter {
    private String startDate;
    private String endDate;
    private String phaseStatus;
    private String sector;
    private String commune;
    private String projectManagerId;
    private String year;
    private String status;
    @Builder.Default
    private Boolean includeArchived = false;
}
