package ma.provinceberkane.cp_myProject._dto.reunion.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReservedSuite {
    private String details;
    private LocalDateTime date;
    private LocalDateTime executedDate;

    private ReservedSuiteStatus reservedSuiteStatus;
    private CaseDestinataire caseDestinataire;
    private String pj;
    private String userId;
}
