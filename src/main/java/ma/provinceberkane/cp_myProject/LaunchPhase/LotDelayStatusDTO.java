package ma.provinceberkane.cp_myProject.LaunchPhase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LotDelayStatusDTO {
    private String lotId;
    private String titled;
    private Integer delayExecuteDay;
    private Integer progressRate;
    private Integer delay;
    private String status;
}
