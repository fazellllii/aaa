package ma.provinceberkane.cp_myProject._dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DispatchWithLot {
    private Dispatch dispatch;
    private Lot lot;
}
