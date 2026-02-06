package ma.provinceberkane.cp_myProject._dto.followingUpPhase.support;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Person;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PersonStatus {
    private String personId;
    private Person personDetails;
    private boolean status;

    /**
     * Custom setter for personDetails that handles both Object and String (JSON) formats.
     * The frontend sometimes serializes personDetails as a JSON string before saving.
     */
    @JsonSetter("personDetails")
    public void setPersonDetails(Object personDetailsValue) {
        if (personDetailsValue == null) {
            this.personDetails = null;
        } else if (personDetailsValue instanceof Person) {
            this.personDetails = (Person) personDetailsValue;
        } else if (personDetailsValue instanceof String) {
            // Parse JSON string to Person object
            String jsonString = (String) personDetailsValue;
            if (jsonString.trim().isEmpty()) {
                this.personDetails = null;
            } else {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    this.personDetails = mapper.readValue(jsonString, Person.class);
                } catch (JsonProcessingException e) {
                    // If parsing fails, set to null
                    this.personDetails = null;
                }
            }
        } else if (personDetailsValue instanceof java.util.Map) {
            // Handle Map (from Jackson deserialization)
            try {
                ObjectMapper mapper = new ObjectMapper();
                String json = mapper.writeValueAsString(personDetailsValue);
                this.personDetails = mapper.readValue(json, Person.class);
            } catch (JsonProcessingException e) {
                this.personDetails = null;
            }
        } else {
            this.personDetails = null;
        }
    }
}
