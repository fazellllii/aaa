package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SortieWithQuantityConsumed {
    private String id;
    private String lotId;
    private List<QuantityConsumed> priceSchedule;
}
