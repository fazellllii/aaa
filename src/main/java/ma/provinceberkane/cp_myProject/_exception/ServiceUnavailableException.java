package ma.provinceberkane.cp_myProject._exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a required microservice is not available in the service registry.
 * Returns HTTP 503 Service Unavailable status.
 */
@ResponseStatus(value = HttpStatus.SERVICE_UNAVAILABLE)
public class ServiceUnavailableException extends RuntimeException {
    
    private final String serviceName;
    
    public ServiceUnavailableException(String serviceName) {
        super("Service '" + serviceName + "' is currently unavailable. Please ensure the service is running and registered with the discovery server.");
        this.serviceName = serviceName;
    }
    
    public ServiceUnavailableException(String serviceName, Throwable cause) {
        super("Service '" + serviceName + "' is currently unavailable. Please ensure the service is running and registered with the discovery server.", cause);
        this.serviceName = serviceName;
    }
    
    public String getServiceName() {
        return serviceName;
    }
    
    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
