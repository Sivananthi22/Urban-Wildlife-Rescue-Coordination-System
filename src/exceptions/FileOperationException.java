package exceptions;

// Thrown when a file cannot be read or written
public class FileOperationException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public FileOperationException(String message) {
        super(message);
    }
}
