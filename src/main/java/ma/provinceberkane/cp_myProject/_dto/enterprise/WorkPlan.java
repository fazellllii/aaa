package ma.provinceberkane.cp_myProject._dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
// Planning Traveaux

public class WorkPlan {

    private String id;
    private String lotId;
    private String marcheNumber;
    private String phase;
    private String dateEndPhase;
    private String dateStartPhase;
    private List<PriceScheduleWorkPlan> priceScheduleWorkPlans;

}
