package ma.provinceberkane.cp_myProject._dto.programingPhase.support;

import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.programingPhase.enumeration.StageConvention;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class Convention {
    private List<Partner> partnerList;
    private StageConvention stageConvention;
    private String motif;
    private LocalDate dateConvention;
    private String attachedDocument;
    private String obeservationConention;
}
