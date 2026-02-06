package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.PriceSchedule;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuantityConsumed {
    private String priceScheduleId;
    private Double quantityConsumed;
    private Double weighting_factor;
    private Double advancement_rate;
    private Double total_advancement;
    private Double price_service;
    private PriceSchedule priceSchedule;


}
