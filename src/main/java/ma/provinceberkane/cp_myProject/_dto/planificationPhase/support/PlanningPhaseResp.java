package ma.provinceberkane.cp_myProject._dto.planificationPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhase;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlanningPhaseResp {
    private String id;
    private PlanningPhase planningPhase;
}
