package exceptions;

// Thrown when a team cannot take another incident
public class TeamUnavailableException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public TeamUnavailableException(String teamId) {
        super("Team " + teamId + " is not available for another incident");
    }
}
