package exceptions;

// Thrown when no incident has the given ID
public class IncidentNotFoundException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public IncidentNotFoundException(String incidentId) {
        super("Incident " + incidentId + " was not found");
    }
}
