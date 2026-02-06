package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.SiteState;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.VisitType;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.WorkRate;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Person;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SortieDto {
    private String id;
    private LotDto lotDto;
    private String technicianId;
    private Person technician;
    private String planningDate;
    private String reelDate;
    private SiteState siteState;
    private int progressRate;
    private List<VisitType> visitType;
    private WorkRate workRate;
    private List<Recommendation> recommendations;
    private List<Observation> observations;
    private boolean validate;
    private List<String> attachedDocument;
    private List<PriceSchedulePhaseS> priceSchedulePhaseS;
    private Double physicalAdvancementRate;
    private Double consumedBudgetBRate;

}