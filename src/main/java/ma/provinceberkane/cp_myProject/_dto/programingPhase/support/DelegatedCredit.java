package ma.provinceberkane.cp_myProject._dto.programingPhase.support;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;


@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class DelegatedCredit {
    private  double workPrice;
    private LocalDate workDate;
    private  double studyPrice;
    private LocalDate studyDate;
    private String attachedDocumentWork;
    private String attachedDocumentStudy;
}
