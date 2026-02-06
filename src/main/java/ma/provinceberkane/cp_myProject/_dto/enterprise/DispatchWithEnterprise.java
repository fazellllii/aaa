package ma.provinceberkane.cp_myProject._dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.TypeDispatch;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DispatchWithEnterprise {
    private String id;
    private String lotId;
    private String numMarche;
    private TypeDispatch typeDispatch;
    private String infoTypeDispatch;
    private List<Etat> etat;
    private String pj;
    private List<Pjetat> pjetats;
    private String comment;
    private String userId;
    private Lot lot;
    private String moa_mod ;
    private LocalDateTime createdAt;
}
