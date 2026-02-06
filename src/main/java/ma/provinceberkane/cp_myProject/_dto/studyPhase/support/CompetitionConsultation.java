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
public class CompetitionConsultation {
    private List<Publication> publications;
    private Enterprise awardedTopographer;
    private LocalDate treasuryVisaDate;
    private LocalDate approvalDate;
    private LocalDate tenderOpeningDate;
    private LocalDate lastPvDate;
    private String tenderFileAttachment;
    private Double estimatedProjectCostDh;
    private Double feeRate;
    private String contractNumber;
    private String contractYear;
    private String lastPageContractFile;
}
