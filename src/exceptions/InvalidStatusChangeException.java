package exceptions;

// Thrown when an incident status change is not allowed
public class InvalidStatusChangeException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public InvalidStatusChangeException(String message) {
        super(message);
    }
}
