package ma.provinceberkane.cp_myProject._dto.reunion.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Person;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class MeetingDto {
    private String id;
    private String instructionId;
    private String instruction;
    private String instructionDescription;
    private String etat;
    private String dateStatus;
    private String motif;
    private Person technician;
    private String titled;
    private String lotId;
    private String componentId;
    private String delay;
    private String Observation;
    private Integer meetingId;
    private String meetingDate;
    private String createdBy;
    private List<Status> status;

}
