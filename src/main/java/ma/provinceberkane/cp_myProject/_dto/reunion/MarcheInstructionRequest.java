package ma.provinceberkane.cp_myProject._dto.reunion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarcheInstructionRequest {
    private String marcheNumber;
    private String instruction;
    private String govInstruction; // "Large" or "Restreinte"
    private String planningId;
    private List<String> enterpriseIds;
    private String instructionDate;
}
