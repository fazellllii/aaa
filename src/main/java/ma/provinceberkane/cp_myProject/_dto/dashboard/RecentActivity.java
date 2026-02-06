package ma.provinceberkane.cp_myProject._dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentActivity {
    private String activityId;
    private String type;
    private String description;
    private String projectId;
    private String projectName;
    private String userId;
    private String userName;
    private String activityDate;
    private String timestamp;
}
