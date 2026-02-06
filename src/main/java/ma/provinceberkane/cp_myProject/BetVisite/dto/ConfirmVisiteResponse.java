package ma.provinceberkane.cp_myProject.BetVisite.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmVisiteResponse {
    private String id;
    private String status;
    private Instant confirmedAt;
    private String message;
}
