package ma.provinceberkane.cp_myProject._dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.RequestStatus;

import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor

public class StatusInfo {
    RequestStatus requestStatus;
    LocalDateTime date;

}
