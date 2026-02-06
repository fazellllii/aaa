package ma.provinceberkane.cp_myProject._dto.programingPhase;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.programingPhase.enumeration.StageProcedure;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.*;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProgrammingPhase {
    private String id;
    private String componentId;
    private List<Program> programs;
    @Schema(description = "cadre project")
    private ProjectFramework projectFramework; //cadre project
    private Sector sector;
    @Schema(description = "foncier")
    private List<LandDetail> landDetailDetails; //Foncier
    private ProjectManager responsibleEntity; //entity charge procedure
    private StageProcedure procedureStage;
    private Date paymentApprovalDate;  // Payment approval date
    private Convention contract; // Contract details
    private ConstructionPermit constructionPermit; // Construction permit details
    private RokhasDemand rokhasDemand;
    private FinancialPlan financialPlan; // Financial plan details
    private DelegatedCredit delegatedCredit; // Delegated credit details
    private ProjectManagerProgram projectManagerProgram; // Project manager details
    private Geolocation geolocation; // Geolocation details
    private String motif;

}
