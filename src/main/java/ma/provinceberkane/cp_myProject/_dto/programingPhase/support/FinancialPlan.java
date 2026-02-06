package ma.provinceberkane.cp_myProject._dto.programingPhase.support;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class FinancialPlan {
    private List<BudgetItem> BudgetItems;
    private String observations;
    private String attachedDocument;
}
