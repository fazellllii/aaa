package ma.provinceberkane.cp_myProject._dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceScheduleWorkPlan {
    private String priceScheduleId;
    private String priceSchedule;
    private String startDate;
    private String deadLine;
}
