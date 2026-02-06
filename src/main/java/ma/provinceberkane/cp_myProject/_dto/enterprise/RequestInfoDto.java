package ma.provinceberkane.cp_myProject._dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestInfoDto {
    private String id;
    private RequestType requestType;
    //N° Decompte

    private String comment;
    private RaisedHand raisedHand;
    private Cps cps;
    private Decompte decompte;
    private Avenant avenant;
    private LotDtoV2 lot;
    private String marcheNumber;
    private List<StatusInfo> statusInfos;
    private String pj;
    private List<Pjetat> pjetats;
    private String userId;
    private LocalDateTime createdAt;

}
