package ma.provinceberkane.cp_myProject._dto.programingPhase.support;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RokhasDemand {
    private  Boolean exists;
    private  String demandNumber;
    private LocalDate demandDate;
//    private  String attachedDocuments;
}
