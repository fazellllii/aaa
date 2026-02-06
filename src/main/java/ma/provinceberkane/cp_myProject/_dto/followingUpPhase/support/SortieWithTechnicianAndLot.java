package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.PersonDto;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SortieWithTechnicianAndLot {
    private String id;
    private LotDto lot;
    private PersonDto technician;
    private String planningDate;
    private boolean validate;
    private String reelDate;


}
