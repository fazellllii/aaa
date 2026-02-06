package ma.provinceberkane.cp_myProject._dto.infocompte;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InfoCompte {
    private String id;
    private String userId;
    private String administration;
    private RoleStatus role;
    private String province;
    String enterpriseId;
    String projectManagerId;
    private LocalDateTime createdAt; // Creation timestamp
    private LocalDateTime updatedAt; // Last updated timestamp
}
