package ma.provinceberkane.cp_myProject._dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.TypeDispatch;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class InfoTypeDispatch {

    private String id;
    private String label;
    private TypeDispatch typeDispatch;
}
