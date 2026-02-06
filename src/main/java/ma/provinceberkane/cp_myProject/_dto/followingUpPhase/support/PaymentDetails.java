package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import ma.provinceberkane.cp_myProject._dto.followingUpPhase.enumeration.Banner;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentDetails {
    private String providerId;
    private Banner banner;
    private String invoiceNumber;
    private LocalDate realizationDate;
    private LocalDate depositDate;
    private double expenseAmount;
    private double retentionAmount;
    private double priceRevisionAmount;
    private double delayPenaltiesAmount;
    private double advanceRefundAmount;
    private double amountReceived;
    private double balanceDue;
    private LocalDate gidDate;
    private String rest;
}
