package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.TypeRecommendation;


import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Recommendation {
    private String id;
    private String recommendationName;
    private TypeRecommendation typeRecommendation;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
