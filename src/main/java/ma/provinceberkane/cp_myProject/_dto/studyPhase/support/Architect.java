package ma.provinceberkane.cp_myProject._dto.studyPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Architect {
    //todo ajouter enum <StudyMode : intern - extern - priseEnChargeParSociete>
    //todo String pjCps;
    // todo String pjTechnicalFile;

    private InfoOPC infoOPC;
    private CompetitionConsultation competition;
    private CompetitionConsultation consultation;
}
