package ma.provinceberkane.cp_myProject._dto.filePayload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.filePayload.support.ModePassationFile;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudyFile {
    private List<ModePassationFile> modePassationFile;

    private String lastPageContractFileCompetition; //Dernier page contrat Competition

    private String tenderFileAttachmentCompetition;//PV ouverture plis Competition

    private String lastPageContractFileConsultation;//Dernier page contrat Consultation

    private String tenderFileAttachmentConsultation;//PV ouverture plis Consultation
}
