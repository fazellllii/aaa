package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.SiteState;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.VisitType;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.WorkRate;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Person;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SortieWithPriceSchedule {

    private String id;
    private String lotId;
    private String technicianId;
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
    //    private List<Object> priceSchedule;
    private List<QuantityConsumedWithPriceSchedule> priceSchedule;
    private boolean validate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


}