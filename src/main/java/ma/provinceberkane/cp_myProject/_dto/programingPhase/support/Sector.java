package ma.provinceberkane.cp_myProject._dto.programingPhase.support;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.programingPhase.enumeration.TypeGeolocalisation;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class Sector {
    private String id;
    private String label;
    private TypeOfService typeOfService;
    private TypeGeolocalisation typeGeolocalisation;

}
