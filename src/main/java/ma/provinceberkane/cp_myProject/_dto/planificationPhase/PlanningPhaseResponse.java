package ma.provinceberkane.cp_myProject._dto.planificationPhase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springdoc.core.converters.models.Sort;

import java.awt.print.Pageable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanningPhaseResponse {
    private List<PlanningPhase> content;
    private int totalPages;
    private long totalElements;
    private boolean last;
    private boolean first;
    private int size;
    private int number;
    private int numberOfElements;
    private boolean empty;
    private Pageable pageable;
    private Sort sort;


}

