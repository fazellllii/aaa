package ma.provinceberkane.cp_myProject._dto.launchPhase;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.launchPhase.enumeration.TypeMarche;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.ProcurementMode;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.Publication;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Launching {
    private String id;
    private String componentId;
    private TypeMarche typeMarche;
    private ProcurementMode procurementMode;
    private List<Publication> infoPublications;
    private String datePublicationPMMP;
    private LocalDateTime createdAt; // Creation timestamp
    private LocalDateTime updatedAt; // Last updated timestamp
}
