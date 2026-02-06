package ma.provinceberkane.cp_myProject._dto.launchPhase.support;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.CommuneDTO;
import ma.provinceberkane.cp_myProject._dto.infocompte.InfoCompte;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseLot {
    private String id;
    private String name;
    private InfoCompte infoCompte;
    private List<CommuneDTO> communes;
    private String documentName;
    private String planningId;
    private String idLot;
    private String numberLot;
    private String titled;
    private String dateVisaTreasurer;
    private String numbMarch;

}
