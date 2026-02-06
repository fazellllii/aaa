package ma.provinceberkane.cp_myProject._dto.programingPhase.support;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class LandDetail {
    private String id;
    private String landTitle;
    private LandStatusModMobilisation landStatusModMobilisation;
    private OtherMobilization otherMobilization;
    private Acquisition acquisition;
    private Expropriation expropriation;


}
