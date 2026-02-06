package ma.provinceberkane.cp_myProject._dto.studyPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.ProjectManager;


import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor


public class InfoOPC {
    private ProjectManager projectManager;
    private ProcurementMode procurementMode;
    private List<ConsistencyDetails> consistencyDetails;
    private Integer durationInDays;
    private Integer durationInMonths;
}
