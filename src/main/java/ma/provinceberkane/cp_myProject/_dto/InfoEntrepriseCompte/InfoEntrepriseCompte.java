package ma.provinceberkane.cp_myProject._dto.InfoEntrepriseCompte;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.enumeration.RoleStatus;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InfoEntrepriseCompte{
    String id;
    String userId;
    String enterpriseId;
    RoleStatus role;
    String province;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
