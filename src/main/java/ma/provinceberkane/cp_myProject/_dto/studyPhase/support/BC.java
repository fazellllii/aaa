package ma.provinceberkane.cp_myProject._dto.studyPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor


public class BC {
    private String label;
    private LocalDate publicationDate;
    private Enterprise awardedTopographer;
    private LocalDate treasuryVisaDate;
    private LocalDate tenderOpeningDate;
    private double amountDhs;
    private double committedAmountDhs;
    private String n_bc;
    private Integer year;
    private String amountAttachment;
}
