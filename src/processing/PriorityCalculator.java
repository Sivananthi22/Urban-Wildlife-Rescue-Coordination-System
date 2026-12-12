package processing;

import enums.AnimalCondition;
import enums.PriorityLevel;
import enums.RiskLevel;
import exceptions.InvalidPriorityException;
import model.RescueIncident;

// Assess Incident Priority: works out the score and the category of an incident.
// It keeps no data of its own, so many threads can use the same object at the same time.
public class PriorityCalculator {
    private static final int DANGER_SCORE = 30;
    private static final int SCORE_PER_ANIMAL = 4;
    private static final int MAX_ANIMALS_SCORED = 5;
    private static final int RISK_WEIGHT_FACTOR = 2;
    private static final int MAX_SCORE = 101;          // 30 + 30 + 20 + 15 + 6

    public int calculateScore(RescueIncident incident) throws InvalidPriorityException {
        if (incident == null) {
            throw new InvalidPriorityException("There is no incident to assess");
        }
        AnimalCondition condition = incident.getAnimal().getCondition();
        RiskLevel riskLevel = incident.getLocation().getRiskLevel();
        if (condition == null || riskLevel == null) {
            throw new InvalidPriorityException("Incident " + incident.getIncidentId()
                    + " has no condition or location risk");
        }

        int score = conditionScore(condition) + locationScore(riskLevel);
        if (incident.isImmediateDanger()) {
            score += DANGER_SCORE;
        }
        score += Math.min(incident.getNumberOfAnimals(), MAX_ANIMALS_SCORED) * SCORE_PER_ANIMAL;
        // Polymorphism: each kind of animal gives its own risk weight
        score += incident.getAnimal().getRiskWeight() * RISK_WEIGHT_FACTOR;

        if (score < 0 || score > MAX_SCORE) {
            throw new InvalidPriorityException("Score " + score + " is outside the valid range");
        }
        return score;
    }

    public PriorityLevel toLevel(int score) throws InvalidPriorityException {

        // Check whether the score is within the valid range.
        if (score < 0 || score > MAX_SCORE) {
            throw new InvalidPriorityException(
                    "Priority score must be between 0 and " + MAX_SCORE
            );
        }

        // Determine the priority level based on the score.
        if (score >= 70) {
            return PriorityLevel.CRITICAL;
        }

        if (score >= 50) {
            return PriorityLevel.HIGH;
        }

        if (score >= 30) {
            return PriorityLevel.MEDIUM;
        }

        return PriorityLevel.LOW;
    }

    // Calculates the priority and stores it in the incident
    public void assess(RescueIncident incident) throws InvalidPriorityException {
        int score = calculateScore(incident);
        incident.setPriority(score, toLevel(score));
    }

    private int conditionScore(AnimalCondition condition) {
        return switch (condition) {
            case INJURED -> 30;
            case TRAPPED -> 25;
            case ABANDONED -> 20;
            case DISPLACED -> 10;
        };
    }

    private int locationScore(RiskLevel riskLevel) {
        return switch (riskLevel) {
            case LOW -> 0;
            case MEDIUM -> 7;
            case HIGH -> 15;
        };
    }
}
