package ma.provinceberkane.cp_myProject._dto.filePayload.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModePassationFile {

    private String tenderFileAttachmentAOR;//PV ouverture plis

    private String cpsAttachmentAOR;//CPS

    private String bidSheetAttachmentAOR;//Bordereau de prix

    private String tenderFileAttachmentAOO;//PV ouverture plis

    private String cpsAttachmentAOO;//CPS

    private String bidSheetAttachmentAOO;//Bordereau de prix

    private String amountAttachment;//Devis adjudicataire

    private String type; //type




}
