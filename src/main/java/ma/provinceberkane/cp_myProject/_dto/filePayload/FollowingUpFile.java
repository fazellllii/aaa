package ma.provinceberkane.cp_myProject._dto.filePayload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.filePayload.support.EngagementFile;
import ma.provinceberkane.cp_myProject._dto.filePayload.support.FollowingUpDetailFile;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FollowingUpFile {
    private List<EngagementFile> engagementFiles;
    private List<FollowingUpDetailFile> followingUpDetailFiles;
}
