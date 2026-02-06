package ma.provinceberkane.cp_myProject._dto.studyPhase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.Architect;
import ma.provinceberkane.cp_myProject._dto.studyPhase.support.Info;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class StudyPhase {
    private String id;
    private String componentId;
    private List<Info> infos;
    private Architect architect; //todo list
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
