package ma.provinceberkane.cp_myProject._dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LotDtoV2 {
    private String id;
    private String titled;
    private Enterprise enterprise;
    private String numbMarch;


}
