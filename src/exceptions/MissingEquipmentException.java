package exceptions;

// Thrown when a team does not have the equipment an incident needs
public class MissingEquipmentException extends RescueSystemException {
    private static final long serialVersionUID = 1L;

    public MissingEquipmentException(String teamId, String incidentId) {
        super("Team " + teamId + " does not have the equipment required for incident " + incidentId);
    }
}
