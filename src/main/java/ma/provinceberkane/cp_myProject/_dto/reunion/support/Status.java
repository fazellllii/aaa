package ma.provinceberkane.cp_myProject._dto.reunion.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.reunion.enumeration.Etat;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Status {
    private String dateStatus;
    private Etat etat;
    private String technicianId;
    private String motif;
}
