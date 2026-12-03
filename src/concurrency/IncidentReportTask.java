package concurrency;

import exceptions.RescueSystemException;
import management.IncidentManager;
import model.RescueIncident;
import validation.IncidentRequest;

// One thread processes one incoming report (many reports are processed at the same time)
public class IncidentReportTask implements Runnable {
    private IncidentManager manager;
    private IncidentRequest request;
    private RescueIncident incident;       // set when the report is accepted
    private String errorMessage;           // set when the report is rejected

    public IncidentReportTask(IncidentManager manager, IncidentRequest request) {
        this.manager = manager;
        this.request = request;
    }

    @Override
    public void run() {
        try {
            incident = manager.reportIncident(request);
        } catch (RescueSystemException e) {
            errorMessage = e.getMessage();
        }
    }

    public RescueIncident getIncident() { return incident; }
    public String getErrorMessage() { return errorMessage; }
}
