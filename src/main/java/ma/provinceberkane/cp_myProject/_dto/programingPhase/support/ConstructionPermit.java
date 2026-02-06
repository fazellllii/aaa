package ma.provinceberkane.cp_myProject._dto.programingPhase.support;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class ConstructionPermit {
    private  Boolean exists;
    private  String permitNumber;
    private LocalDate permitDate;
    private  String attachedDocuments;
}
