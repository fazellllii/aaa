package ma.provinceberkane.cp_myProject.BetVisite.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "bet_visites")
public class BetVisite {
    @Id
    private String id;

    @Field("bet_user_id")
    private String betUserId;

    @Field("lot_id")
    private String lotId;

    @Field("created_by")
    private String createdBy;

    @Field("created_at")
    private Instant createdAt;

    private String title;
    private String objective;
    private String status;

    @Field("confirmed_at")
    private Instant confirmedAt;

    private Integer delayExecuteDay;
}
