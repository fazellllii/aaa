package ma.provinceberkane.cp_myProject.BetVisite.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "sorties")
public class BetVisiteSortie {
    @Id
    private String id;

    @Field("lot_id")
    private String lotId;

    @Field("technician_id")
    private String technicianId;

    @Field("planning_date")
    private String planningDate;

    @Field("reel_date")
    private String reelDate;

    @Field("visit_type")
    private List<String> visitType;

    @Field("progress_rate")
    private Integer progressRate;

    @Field("site_state")
    private String siteState;

    @Field("work_rate")
    private String workRate;

    private Boolean validate;
    private List<String> attachedDocument;

    @Field("created_at")
    private Instant createdAt;
}
