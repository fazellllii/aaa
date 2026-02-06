package ma.provinceberkane.cp_myProject._dto.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.TypeEnterprise;


@Data
@AllArgsConstructor
@NoArgsConstructor

public class Enterprise {
    private String id;
    private String name;
    private String ice;
    private String iff;
    private String ownerFirstname;
    private String ownerLastname;
    private String address;
    private String email;
    private String tel;
    private String fax;
    private String rib;
    private TypeEnterprise type;
}
