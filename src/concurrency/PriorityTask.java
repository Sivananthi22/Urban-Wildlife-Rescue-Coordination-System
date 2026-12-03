package concurrency;

import exceptions.InvalidPriorityException;
import model.RescueIncident;
import processing.PriorityCalculator;

// One thread calculates the priority of one incident
public class PriorityTask implements Runnable {
    private PriorityCalculator calculator;
    private RescueIncident incident;
    private String errorMessage;

    public PriorityTask(PriorityCalculator calculator, RescueIncident incident) {
        this.calculator = calculator;
        this.incident = incident;
    }

    @Override
    public void run() {
        try {
            calculator.assess(incident);
        } catch (InvalidPriorityException e) {
            errorMessage = e.getMessage();
        }
    }

    public RescueIncident getIncident() { return incident; }
    public String getErrorMessage() { return errorMessage; }
}
