package ma.provinceberkane.cp_myProject._dto.planificationPhase;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.PhaseStatus;
import ma.provinceberkane.cp_myProject._dto.enumeration.Status;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.Reference;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.TriggerElement;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PlanningPhase {
    private String id; // Unique identifier for the planning
    private String idea; // Description or concept behind the planning
    private String objective; // Objective of the planning
    private PhaseStatus phaseStatus; // Overall status of the planning phase
    private Reference reference;
    private String constraintIdentification; // Constraints identification
    private TriggerElement triggerElement; // Trigger associated with this planning
    private LocalDate ideaDate; // Date of the idea
    private LocalDateTime createdAt; // Creation timestamp
    private LocalDateTime updatedAt; // Last updated timestamp
    private String createdByUserId; // ID of the user who created the planning
    private String updatedByUserId; // ID of the user who last updated the planning
    private Status status; // List of statuses over time
    private RoleStatus roleStatus;
    private LocalDate dateIdeaToProject;
}
