package exceptions;

// Thrown when team data is missing or invalid, or a team ID is already used
public class InvalidTeamException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public InvalidTeamException(String message) {
        super(message);
    }
}
