package ma.provinceberkane.cp_myProject._dto.studyPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor


public class AOO {
    private List<Publication> publications;
    private Enterprise awardedTopographer;
    private LocalDate treasuryVisaDate;
    private LocalDate approvalDate;
    private LocalDate tenderOpeningDate;
    private double amountDhs;
    private double committedAmountDhs;
    private String marketNumber;
//    private String n_bc;
    private Integer year;
    private String tenderFileAttachment;
    private String cpsAttachment;
    private String bidSheetAttachment;

}
