package ma.provinceberkane.cp_myProject._dto.filePayload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LaunchFile {
private String titled;
    private String opinion; // Avis
    private String openingReport; // PVouvertureplis
    private String CPS; // Special administrative clauses
    private String treasurerRejections; // Rejets du tresorier
    private String detailedPriceSchedule; // Bordreau des prix-détail estimatif
    private String architectEstimate; // Devis estimation d'architecte
    private String others;
}
