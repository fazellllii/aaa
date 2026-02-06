package ma.provinceberkane.cp_myProject._dto.reunion.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.LotDto;
import ma.provinceberkane.cp_myProject._dto.reunion.enumeration.GovInstruction;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GovernorInstructionwithplaningDto {
    private String id;
    private LotDto lot;
    private List<CaseDestinataire> caseDestinataire;
    private GovInstruction govInstruction;
    private String instructionDate;
    private String instruction;
    private String planningName;
    private String planningId;
    private List<ReservedSuite> reservedSuite;
}
