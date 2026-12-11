package exceptions;

// Thrown when an incident ID is already used
public class DuplicateIncidentException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public DuplicateIncidentException(String incidentId) {
        super("Incident ID " + incidentId + " already exists");
    }
}
