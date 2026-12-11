package exceptions;

// Thrown when the information needed for the priority is missing or invalid
public class InvalidPriorityException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public InvalidPriorityException(String message) {
        super(message);
    }
}
