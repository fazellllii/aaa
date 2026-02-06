package ma.provinceberkane.cp_myProject._dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class StatusInfoAndEtatPj {
   StatusInfo statusInfos;
   String pj;
   Pjetat pjetats;
   String motif;

   
}
