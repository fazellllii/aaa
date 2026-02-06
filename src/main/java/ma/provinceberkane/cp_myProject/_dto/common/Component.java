package ma.provinceberkane.cp_myProject._dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhase;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Component {
    private String id;
    private String name;
    private PlanningPhase planningPhase;
     private List<CommuneDTO> communes;
 //   private List<Commune> communes;
    private String documentName; // Refers to the name of the document `pj`
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
