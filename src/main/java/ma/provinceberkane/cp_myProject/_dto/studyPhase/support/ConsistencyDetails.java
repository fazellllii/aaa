package ma.provinceberkane.cp_myProject._dto.studyPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.StudyType;


import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConsistencyDetails {
    private String id;
    private String label;
    private List<StudyType> studyTypes;
}
