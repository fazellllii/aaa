package ma.provinceberkane.cp_myProject._dto.programingPhase.support;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class ProjectManagerProgram {
    private ProjectManager projectManager_MO;
    private ProjectManager projectManager_MD;
    private String attachedDocument;
}
