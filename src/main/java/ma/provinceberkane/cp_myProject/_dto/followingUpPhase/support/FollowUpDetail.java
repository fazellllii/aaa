package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FollowUpDetail {
    private String providerId;
    private String type;
//    private StatusOrderService statusOrderService;
    private StatusOrderService statusOrderService;
    private String dateEffect;
    private String reason;
    private String documentName;
    private String provisionalReceiptDate;
    private String finalReceiptDate;
    private LocalDate createdAt;
    private LocalDate updateAt;
}
