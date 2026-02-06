package ma.provinceberkane.cp_myProject._dto.filePayload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.filePayload.support.FoncierFile;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProgrammingFile {

    private List<FoncierFile> FoncierFiles;

    private String agreementDocument;// Convention

    private String financialPlan; // montageFinancier

    private String workAttachment;// pjTravaux

    private String studyAttachment;// pjEtude

    private String permit; // Permit de construction

}
