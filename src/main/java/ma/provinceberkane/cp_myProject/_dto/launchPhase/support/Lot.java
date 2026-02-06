package ma.provinceberkane.cp_myProject._dto.launchPhase.support;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.PriceSchedule;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Lot {
    private String id;
    private String LaunchingId;
    private String numberLot;
    private String titled;
    private double estimateTtcFigure;
    private String estimationTtcLabel;
    private double estimateTtcPj;
    private double amountProvisionalDepositFigure;
    private String amountProvisionalDepositLabel;
    private String dateVisitPlaces;
    private double ratePenaltiesDelayPercentage;
    private String ratePenaltyLateLabel;
    private String indexRevisionPriceIndex1;
    private String indexRevisionPriceIndex2;
    private String openingDateOfTheFolds; //date_ouverture_plis
    private String attributionDate;
    private Enterprise enterprise;
    private double initialMarchAmount;
    private double initialAmountCommitted;
    private String numbMarch;
    private String delayExecuteDay;
    private String prevStartDate;
    private String dateVisaTreasurer;
    private String approvalDate;
    private Double Tva;
    private Double physicalAdvancementRate;
    private Double consumedBudgetBRate;

    private String opinion; // Avis
    private String openingReport; // PVouvertureplis
    private String cps; // Special administrative clauses
    private String treasurerRejections; // Rejets du tresorier
    private String detailedPriceSchedule; // Bordreau des prix-détail estimatif
    private String architectEstimate; // Devis estimation d'architecte
    private String others;

    private List<PriceSchedule> priceScheduleList;

}
