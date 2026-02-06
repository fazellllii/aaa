package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuantityConsumedWithPriceSchedule {
    private String priceScheduleId;
    private Double quantityConsumed;
    private String serviceDescription;
    private String unit;
    private Double unitPrice;
    private Double totalPrice;
    private Double quantity;
}
