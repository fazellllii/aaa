package ma.provinceberkane.cp_myProject._dto.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommuneDTO {
    private String commune;
    private String region;
    private String province;
}
