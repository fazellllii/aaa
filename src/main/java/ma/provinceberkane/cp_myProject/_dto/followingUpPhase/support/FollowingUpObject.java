package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FollowingUpObject {

    private String id;
    private String object;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
