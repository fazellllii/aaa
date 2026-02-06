package ma.provinceberkane.cp_myProject._dto.studyPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuantitySortie {
    private double quantity;
    private LocalDateTime dateSortie;

}
