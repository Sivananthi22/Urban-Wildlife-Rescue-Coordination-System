package exceptions;

// Custom checked exception: the caller must handle it
// Every other exception of the system extends this one (generalization)
public class RescueSystemException extends Exception {
    private static final long serialVersionUID = 1L;

    public RescueSystemException(String message) {
        super(message);
    }
}
