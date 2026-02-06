package ma.provinceberkane.cp_myProject._dto.filePayload.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FoncierFile {
    private String landTitle; //titre foncier

    private String donationContract;// contrat Don

    private String leaseContract;// contrat Location

    private String contributionContract;// contrat Contribution

    private String exchangeContract; // contrat Echange

    private String conventionalContract;// contrat Conventionne

    private String acquisitionReport;// pvAcquisition

    private String administrativeExpropriationReport;// pvExpropriationAdm

    private String judicialExpropriationReport;// pvExpropriationJud
}
