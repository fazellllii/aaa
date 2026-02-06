package ma.provinceberkane.cp_myProject._dto.common;

public record MessageResponse(String message, Object object) {
    public MessageResponse(String message) {
        this(message, null);

    }

}
