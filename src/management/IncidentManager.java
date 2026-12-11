package management;

import enums.AnimalCondition;
import enums.AnimalType;
import enums.EquipmentType;
import enums.IncidentStatus;
import enums.RiskLevel;
import exceptions.DuplicateIncidentException;
import exceptions.IncidentNotFoundException;
import exceptions.InvalidStatusChangeException;
import exceptions.InvalidTeamException;
import exceptions.RescueSystemException;
import model.RescueIncident;
import model.RescueTeam;
import model.Reporter;
import processing.PriorityCalculator;
import validation.IncidentRequest;
import validation.IncidentValidator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Holds all the incidents and the reporters.
// Aggregation: IncidentManager o-- RescueIncident (the incidents are created by a Reporter and added here)
// Methods that change the lists are synchronized, because many threads can report at the same time.
public class IncidentManager {
    private List<RescueIncident> incidents = new ArrayList<>();
    private Map<String, Reporter> reporters = new HashMap<>();
    private IncidentValidator validator;
    private PriorityCalculator calculator;

    public IncidentManager(IncidentValidator validator, PriorityCalculator calculator) {
        this.validator = validator;
        this.calculator = calculator;
    }

    // Report Incident: validate, create, assess the priority and store
    public RescueIncident reportIncident(IncidentRequest request) throws RescueSystemException {
        validator.validate(request);                                       // Validate Incident Details

        AnimalType type = validator.parseAnimalType(request.getAnimalType());
        AnimalCondition condition = validator.parseCondition(request.getCondition());
        RiskLevel risk = validator.parseRiskLevel(request.getRiskLevel());
        int count = validator.parseNumberOfAnimals(request.getNumberOfAnimals());
        boolean danger = validator.parseImmediateDanger(request.getImmediateDanger());
        List<EquipmentType> equipment = validator.parseEquipment(request.getRequiredEquipment());

        Reporter reporter = findOrCreateReporter(request.getReporterName(), request.getReporterPhone(),
                request.getReporterEmail(), validator.parseStaffMember(request.getStaffMember()));
        RescueIncident incident = reporter.reportIncident(type, condition, request.getAddress().trim(),
                risk, count, danger, equipment);                           // Generate Incident ID

        calculator.assess(incident);                                       // Assess Incident Priority
        addIncident(incident);
        return incident;
    }

    // The same phone number always gives the same reporter
    public synchronized Reporter findOrCreateReporter(String name, String phone, String email,
                                                      boolean staffMember) {
        String key = phone.trim();
        Reporter reporter = reporters.get(key);
        if (reporter == null) {
            reporter = new Reporter(name.trim(), key, email.trim(), staffMember);
            reporters.put(key, reporter);
        }
        return reporter;
    }

    public synchronized void addIncident(RescueIncident incident) throws DuplicateIncidentException {
        if (exists(incident.getIncidentId())) {
            throw new DuplicateIncidentException(incident.getIncidentId());
        }
        incidents.add(incident);
    }

    public synchronized boolean exists(String incidentId) {
        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equals(incidentId)) {
                return true;
            }
        }
        return false;
    }

    public synchronized RescueIncident findById(String incidentId) throws IncidentNotFoundException {
        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equalsIgnoreCase(incidentId.trim())) {
                return incident;
            }
        }
        throw new IncidentNotFoundException(incidentId);
    }

    // Critical first (uses RescueIncident.compareTo)
    public synchronized List<RescueIncident> getSortedIncidents() {
        List<RescueIncident> copy = new ArrayList<>(incidents);
        Collections.sort(copy);
        return copy;
    }

    public synchronized List<RescueIncident> getPendingIncidents() {
        List<RescueIncident> pending = new ArrayList<>();
        for (RescueIncident incident : getSortedIncidents()) {
            if (incident.getStatus() == IncidentStatus.PENDING_ASSIGNMENT) {
                pending.add(incident);
            }
        }
        return pending;
    }

    // Assign Rescue Team: the incident must be pending and the team must handle the animal.
    // RescueIncident.assignTeam() then checks the equipment and the workload in one step,
    // so two threads can never take the last place of a team.
    public void assignTeam(RescueIncident incident, RescueTeam team) throws RescueSystemException {
        if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            throw new InvalidStatusChangeException("Incident " + incident.getIncidentId()
                    + " is already assigned");
        }
        if (!team.canHandle(incident.getAnimal())) {
            throw new InvalidTeamException("Team " + team.getTeamId() + " cannot handle "
                    + incident.getAnimal().getAnimalType() + " incidents");
        }
        incident.assignTeam(team);
    }

    // Update Incident Status: only these changes are allowed
    // ASSIGNED -> IN_PROGRESS, ASSIGNED -> COMPLETED, IN_PROGRESS -> COMPLETED
    public void updateStatus(RescueIncident incident, IncidentStatus newStatus)
            throws InvalidStatusChangeException {
        IncidentStatus current = incident.getStatus();
        boolean allowed = (current == IncidentStatus.ASSIGNED
                && (newStatus == IncidentStatus.IN_PROGRESS || newStatus == IncidentStatus.COMPLETED))
                || (current == IncidentStatus.IN_PROGRESS && newStatus == IncidentStatus.COMPLETED);
        if (!allowed) {
            throw new InvalidStatusChangeException("Status cannot change from " + current
                    + " to " + newStatus);
        }
        incident.updateStatus(newStatus);
    }
}
