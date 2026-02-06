package ma.provinceberkane.cp_myProject._dto.programingPhase.support;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.enumeration.Status;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Person {
    private String id;
    private String userId;
    private String notificationId;
    private String LastName ;
    private String firstName ;
    private String tel ;
    private String email;
    private String photo;
    private ProjectManager administration;
    private Enterprise enterprise;
//    private Administration administration;
    private String address;
    private String quality;
    private Status status;
}
