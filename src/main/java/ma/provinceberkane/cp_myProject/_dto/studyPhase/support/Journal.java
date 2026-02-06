package ma.provinceberkane.cp_myProject._dto.studyPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.PublicationType;


@Data
@AllArgsConstructor
@NoArgsConstructor

public class Journal {
    private  String id;
    private String label;
    private PublicationType publicationType;
}
