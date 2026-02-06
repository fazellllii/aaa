package ma.provinceberkane.cp_myProject._dto.reunion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarcheInstructionResponse {
    @Builder.Default
    private boolean success = false;
    private String marcheNumber;
    private String instructionId;
    @Builder.Default
    private int lotsCount = 0;
    @Builder.Default
    private List<String> lotIds = new ArrayList<>();
    @Builder.Default
    private int enterprisesNotifiedCount = 0;
    @Builder.Default
    private List<String> enterpriseIds = new ArrayList<>();
    private String errorMessage;
    private String message;
}
