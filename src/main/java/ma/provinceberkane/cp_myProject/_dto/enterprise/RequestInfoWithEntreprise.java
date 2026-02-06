package ma.provinceberkane.cp_myProject._dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestInfoWithEntreprise {
    private String id;
    private RequestType requestType;
    //N° Decompte
    private String statementNumber;

    private String comment;
    private RaisedHand raisedHand;
    private Cps cps;
    private Avenant avenant;
    private Decompte decompte;
    private String lotId;
    private String marcheNumber;
    private List<StatusInfo> statusInfos;
    private String motif;
    private String dateAcuseReception;
    private String pj;
    private List<Pjetat> pjetats;
    private Enterprise enterprise;
    private LocalDateTime createdAt;

}
