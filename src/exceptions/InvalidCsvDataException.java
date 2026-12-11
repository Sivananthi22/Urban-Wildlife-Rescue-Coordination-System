package exceptions;

// Thrown when a line of a CSV file cannot be understood
public class InvalidCsvDataException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public InvalidCsvDataException(String message) {
        super(message);
    }
}
