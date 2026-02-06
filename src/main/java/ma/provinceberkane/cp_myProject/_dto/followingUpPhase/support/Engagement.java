package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.Banner;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Engagement {
    private String providerId;
    private double commitmentAmount;
    private double amendmentAmount;
    private String totalAmount;
    private String commitmentDocument;
    private String amendmentDocument;
    private Banner banner;
    private LocalDate date;
}
