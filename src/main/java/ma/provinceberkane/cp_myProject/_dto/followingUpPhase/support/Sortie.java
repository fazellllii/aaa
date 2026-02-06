package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.EtatSortie;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.SiteState;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.VisitType;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.WorkRate;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Person;


import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Sortie {

    private String id;
    private String lotId;
    private String technicianId;
    private String userId;
    private Person technician;
    private String planningDate;
    private String reelDate;
    private List<VisitType> visitType;
    private List<FollowingUpObject> followingUpObjects;
    private int progressRate;
    private SiteState siteState;
    private WorkRate workRate;
    private List<Recommendation> recommendations;
    private List<Observation> observations;
    private List<QuantityConsumed> priceSchedule;

    private EtatSortie validatedByArchitect;
    private LocalDateTime DateValidatedByArchitect;
    private EtatSortie validatedByBet;
    private LocalDateTime DateValidatedByBet;

    private boolean validate;
    private List<String> attachedDocument;

    private Double physicalAdvancementRate;
    private Double consumedBudgetBRate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}