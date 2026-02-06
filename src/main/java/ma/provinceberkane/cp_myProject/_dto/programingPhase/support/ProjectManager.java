package ma.provinceberkane.cp_myProject._dto.programingPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.programingPhase.enumeration.TypeMasterWorker;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectManager {
    private String id;
    private String label;
    private TypeMasterWorker typeMasterWorker;

}
