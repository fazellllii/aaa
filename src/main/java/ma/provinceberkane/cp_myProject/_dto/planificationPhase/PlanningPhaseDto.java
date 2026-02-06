package ma.provinceberkane.cp_myProject._dto.planificationPhase;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.enumeration.Status;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.PhaseStatus;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.Reference;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.support.TriggerElement;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PlanningPhaseDto {
    private String id; // Unique identifier for the planning
    private String idea; // Description or concept behind the planning
    private String objective; // Objective of the planning
    private PhaseStatus phaseStatus; // Overall status of the planning phase
    private String constraintIdentification; // Constraints identification
    private Reference reference;
    private TriggerElement triggerElement; // Trigger associated with this planning
    private LocalDate ideaDate; // Date of the idea
   // Last updated timestamp
    private InfoCompte infoCompte; // ID of the user who created the planning

    private Status status; // List of statuses over time
    private RoleStatus roleStatus;
}
