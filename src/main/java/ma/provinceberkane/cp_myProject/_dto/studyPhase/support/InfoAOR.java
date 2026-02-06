package ma.provinceberkane.cp_myProject._dto.studyPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;


import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InfoAOR {
    private Integer letterNumber;
    private LocalDate date;
    private Enterprise enterprise;
}
