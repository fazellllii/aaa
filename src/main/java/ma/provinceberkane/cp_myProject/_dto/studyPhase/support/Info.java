package ma.provinceberkane.cp_myProject._dto.studyPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.StudyType;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Info {
    //todo ajouter enum <StudyMode  : intern - extern - priseEnChargeParEnterprise>
    //todo String pjCps;
    // todo String pjTechnicalFile;
    private InfoOPC infoOPC;
    private AOO aoo;
    private BC bc;
    private AOR aor;
    private StudyType studyType;
}
