package ma.provinceberkane.cp_myProject._dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Commune {
    private String id; // Unique identifier for the commune
    private String name; // Name of the commune in French
    private String nameAr; // Name of the commune in Arabic
    private Province province;
}
