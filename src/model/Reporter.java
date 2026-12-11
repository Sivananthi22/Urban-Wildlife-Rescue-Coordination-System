package model;

import enums.AnimalCondition;
import enums.AnimalType;
import enums.EquipmentType;
import enums.IncidentStatus;
import enums.PriorityLevel;
import enums.RiskLevel;
import exceptions.TeamUnavailableException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Reporter extends Person {
    private boolean staffMember;
    // Association: Reporter 1 -- 0..* RescueIncident (bi-directional)
    private List<RescueIncident> incidents = new ArrayList<>();

    public Reporter(String name, String phone, String email, boolean staffMember) {
        super(name, phone, email);
        this.staffMember = staffMember;
    }

    public RescueIncident reportIncident(AnimalType animalType, AnimalCondition condition,
                                         String address, RiskLevel riskLevel, int numberOfAnimals,
                                         boolean immediateDanger, List<EquipmentType> requiredEquipment) {
        // the incident constructor links both ends of the association
        return new RescueIncident(RescueIncident.generateId(), this, animalType, condition,
                address, riskLevel, numberOfAnimals, immediateDanger, requiredEquipment);
    }

    // Creates an incident again from saved data (used when loading the CSV file)
    public RescueIncident restoreIncident(String incidentId, AnimalType animalType,
                                          AnimalCondition condition, String address,
                                          RiskLevel riskLevel, int numberOfAnimals,
                                          boolean immediateDanger,
                                          List<EquipmentType> requiredEquipment,
                                          LocalDateTime reportTime, IncidentStatus status,
                                          int score, PriorityLevel level, RescueTeam team)
            throws TeamUnavailableException {
        RescueIncident incident = new RescueIncident(incidentId, this, animalType, condition,
                address, riskLevel, numberOfAnimals, immediateDanger, requiredEquipment);
        try {
            incident.restoreState(reportTime, status, score, level, team);
        } catch (TeamUnavailableException e) {
            removeIncident(incident);      // keep both ends of the association consistent
            throw e;
        }
        RescueIncident.raiseCounterFor(incidentId);
        return incident;
    }

    // Called only by RescueIncident, so both ends of the association stay consistent.
    // synchronized: several threads may add incidents for the same reporter at once
    synchronized void addIncident(RescueIncident incident) {
        if (!incidents.contains(incident)) {
            incidents.add(incident);
        }
    }

    private synchronized void removeIncident(RescueIncident incident) {
        incidents.remove(incident);
    }

    public boolean isStaffMember() { return staffMember; }
    public synchronized List<RescueIncident> getIncidents() { return new ArrayList<>(incidents); }

    @Override
    public String getRole() {
        return staffMember ? "Staff reporter" : "Public reporter";
    }
}
