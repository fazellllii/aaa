package ma.provinceberkane.cp_myProject._dto.reunion.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.PersonStatus;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CaseDestinataireDTO {
    private String lotId;
    private String componentId;
    private List<PersonStatus> responsiblesStatus;
    private Lot lot;
    private Enterprise competitionTopographer;
    private Enterprise awardedTopographer;


}

