package ma.provinceberkane.cp_myProject._dto.reunion;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus;
import ma.provinceberkane.cp_myProject._dto.reunion.support.Status;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Meeting {
    private String id;
    private String instructionId;
    private String instructionDescription;
    private List<Status> status;
    private String lotId;
    private String componentId;
    private String meetingDate;
    private String delay;
    private String Observation;
    private Integer meetingId;
    private String createdBy;
    private RoleStatus roleStatus;

}
