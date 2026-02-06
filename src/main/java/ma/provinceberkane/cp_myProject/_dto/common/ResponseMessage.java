package ma.provinceberkane.cp_myProject._dto.common;

public record ResponseMessage<T>(String message, T object) {
    public ResponseMessage(String message) {
        this(message, null);
    }
}
