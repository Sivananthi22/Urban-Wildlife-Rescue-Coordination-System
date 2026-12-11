package exceptions;

// Thrown when a detail of an incident report is invalid
public class InvalidIncidentDataException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public InvalidIncidentDataException(String message) {
        super(message);
    }
}
