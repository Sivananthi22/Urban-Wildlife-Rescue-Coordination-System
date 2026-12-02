package model;

import enums.AnimalCondition;
import enums.AnimalType;
import enums.EquipmentType;
import enums.IncidentStatus;
import enums.PriorityLevel;
import enums.RiskLevel;
import exceptions.MissingEquipmentException;
import exceptions.TeamUnavailableException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

// final: no subclasses, so passing "this" in the constructor is safe
// Realization: implements Comparable, so incidents can be sorted by priority
public final class RescueIncident implements Comparable<RescueIncident> {
    // Thread-safe counter, so two threads never get the same incident ID
    private static final AtomicInteger counter = new AtomicInteger(1000);

    private String incidentId;
    private LocalDateTime reportTime;
    private Reporter reporter;            // association (bi-directional)
    private Animal animal;                // composition
    private Location location;            // composition
    private int numberOfAnimals;
    private boolean immediateDanger;
    private List<EquipmentType> requiredEquipment;
    private RescueTeam assignedTeam;      // association (one-way), null until assigned
    private int priorityScore;
    private PriorityLevel priorityLevel;
    private IncidentStatus status;

    // package-private: incidents are created only through Reporter.reportIncident(),
    // so an incident always has a reporter
    RescueIncident(String incidentId, Reporter reporter, AnimalType animalType,
                   AnimalCondition condition, String address, RiskLevel riskLevel,
                   int numberOfAnimals, boolean immediateDanger,
                   List<EquipmentType> requiredEquipment) {
        if (numberOfAnimals <= 0) {
            throw new IllegalArgumentException("Number of animals must be at least 1");   // unchecked
        }
        this.incidentId = incidentId;
        this.reportTime = LocalDateTime.now();
        this.reporter = reporter;
        // Composition: the parts (Animal, Location) are created INSIDE the whole
        this.animal = createAnimal(animalType, condition);
        this.location = new Location(address, riskLevel);
        this.numberOfAnimals = numberOfAnimals;
        this.immediateDanger = immediateDanger;
        this.requiredEquipment = (requiredEquipment == null)
                ? new ArrayList<>() : new ArrayList<>(requiredEquipment);
        this.status = IncidentStatus.PENDING_ASSIGNMENT;
        this.priorityLevel = PriorityLevel.LOW;
        this.priorityScore = 0;
        reporter.addIncident(this);        // keep the association consistent
    }

    static String generateId() {
        return "INC" + counter.incrementAndGet();
    }

    private static Animal createAnimal(AnimalType type, AnimalCondition condition) {
        return switch (type) {
            case BIRD -> new Bird(condition);
            case REPTILE -> new Reptile(condition);
            case MAMMAL -> new Mammal(condition);
        };
    }

    // synchronized: two coordinators must not assign the same incident at once
    public synchronized void assignTeam(RescueTeam team)
            throws TeamUnavailableException, MissingEquipmentException {
        if (status != IncidentStatus.PENDING_ASSIGNMENT) {
            throw new IllegalStateException("Incident " + incidentId + " is already assigned");   // unchecked
        }
        if (!team.hasAllEquipment(requiredEquipment)) {
            throw new MissingEquipmentException(team.getTeamId(), incidentId);
        }
        team.reserveSlot();                // may throw TeamUnavailableException
        this.assignedTeam = team;
        this.status = IncidentStatus.ASSIGNED;
    }

    public synchronized void updateStatus(IncidentStatus newStatus) {
        // Release Rescue Team: a completed rescue frees the team
        if (newStatus == IncidentStatus.COMPLETED && status != IncidentStatus.COMPLETED
                && assignedTeam != null) {
            assignedTeam.releaseSlot();
        }
        this.status = newStatus;
    }

    public synchronized void setPriority(int score, PriorityLevel level) {
        this.priorityScore = score;
        this.priorityLevel = level;
    }

    // Critical first, then the higher score, then the older report
    @Override
    public int compareTo(RescueIncident other) {
        int byLevel = priorityLevel.compareTo(other.priorityLevel);
        if (byLevel != 0) {
            return byLevel;
        }
        int byScore = Integer.compare(other.priorityScore, priorityScore);
        if (byScore != 0) {
            return byScore;
        }
        return reportTime.compareTo(other.reportTime);
    }

    public String getIncidentId() { return incidentId; }
    public LocalDateTime getReportTime() { return reportTime; }
    public Reporter getReporter() { return reporter; }
    public Animal getAnimal() { return animal; }
    public Location getLocation() { return location; }
    public int getNumberOfAnimals() { return numberOfAnimals; }
    public boolean isImmediateDanger() { return immediateDanger; }
    public List<EquipmentType> getRequiredEquipment() { return new ArrayList<>(requiredEquipment); }
    public synchronized RescueTeam getAssignedTeam() { return assignedTeam; }
    public synchronized int getPriorityScore() { return priorityScore; }
    public synchronized PriorityLevel getPriorityLevel() { return priorityLevel; }
    public synchronized IncidentStatus getStatus() { return status; }
}