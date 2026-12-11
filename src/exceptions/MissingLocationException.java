package exceptions;

// Thrown when an incident has no location
public class MissingLocationException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public MissingLocationException(String message) {
        super(message);
    }
}
