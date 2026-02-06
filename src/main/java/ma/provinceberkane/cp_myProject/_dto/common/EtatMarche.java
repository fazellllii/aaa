package ma.provinceberkane.cp_myProject._dto.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.enumeration.StateOfComponent;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class EtatMarche {
    private String id;
    private StateOfComponent stateOfComponent;
    private String observation;
    private Date dateEtatMarche;
    private  String attachedDocuments;
    private String componentId;

}
