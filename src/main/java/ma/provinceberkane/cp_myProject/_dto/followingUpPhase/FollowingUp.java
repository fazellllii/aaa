package ma.provinceberkane.cp_myProject._dto.followingUpPhase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Engagement;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.FollowUpDetail;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.PaymentDetails;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.PersonStatus;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FollowingUp {
    private String id;
    private String componentId;
    List<PersonStatus> responsiblesStatus;
    List<PersonStatus> representatives;
    private String lotId;
    List<FollowUpDetail> followUpDetails;
    private List<Engagement> engagement;
    List<PaymentDetails> paymentDetails;
    private LocalDateTime createdAt;



}
