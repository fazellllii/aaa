package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.studyPhase.enumeration.PhaseEnum;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceSchedulePhaseS {
    private String id;
    private Integer priceNumber;
    private String serviceDescription;
    private String unit;
    private Double quantity;
    private Double unitPrice;
    private Double totalPrice;
    private Double  estimatePrice;
    private QuantityConsumed quantityConsumedlast;
    private String lotId;
    private String studyTypeId;
    private PhaseEnum phaseEnum;
    private LocalDateTime createdAt;
}
