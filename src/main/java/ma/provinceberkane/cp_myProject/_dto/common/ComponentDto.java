package ma.provinceberkane.cp_myProject._dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ComponentDto {
    private String id;
    private String name;
    private InfoCompte infoCompte;
 //   private List<Commune> communes;
    private List<CommuneDTO> communes;
    private String documentName;
    private String planningId;
}
