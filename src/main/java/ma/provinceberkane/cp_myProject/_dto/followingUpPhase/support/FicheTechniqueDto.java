package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.FinancialPlan;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.ProjectManager;
import ma.provinceberkane.cp_myProject._dto.studyPhase.StudyPhase;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FicheTechniqueDto {
    private String marketTitle; // Intitulé marché
    private String marketNumber; // Marché N°
    private List<ConventionalDto> conventionalDto; // Conventionné
    private List<FinancialPlan> financialPlans ; // Montage financier
    private Double delegatedCreditWorkStudies; // Crédit délégué en DHS (travaux)
    private ProjectManager projectManagerProgram;
    private StudyPhase studyPhase;
    private Double initialMarchAmount; // Montant initial du marché T.T.C
    private Double initialAmountCommitted; // Montant total engagé (travaux)
    private String adjudicatedCompany; // Société adjudicataire
    private Integer delayExecuteDay; // Délai d'exécution global en jours
    /////////////////
    private Double overallProgressRate; // Taux d'avancement global
    private Double totalExpense; // Montant dépensé T.T.C
    private String provisionalReceptionDate; // Date réception provisoire
    private String finalReceptionDate; // Date réception définitive
    private String marketStatus; // Etat marché/AO
    private String keyHandoverDate; // Date remise des clés


}
