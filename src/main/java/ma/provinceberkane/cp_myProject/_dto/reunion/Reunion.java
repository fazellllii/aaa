package ma.provinceberkane.cp_myProject._dto.reunion;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Reunion {
    private Long idReunion;
    private String theme;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Boolean isConfidential;
    private Integer idSalle;
    private Integer idPresid;
    private Integer idUtilisateur;
    private Long idReunionSuiv;
}
