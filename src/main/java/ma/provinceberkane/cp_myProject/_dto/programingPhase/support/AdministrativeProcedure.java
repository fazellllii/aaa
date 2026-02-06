package ma.provinceberkane.cp_myProject._dto.programingPhase.support;

import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class AdministrativeProcedure {
    private List<Person> persons;
    private List<ProjectManager> administrations;
    private LocalDate date;
    private double amount ;
    private String attachedDocument;
}
