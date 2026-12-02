package model;

import enums.AnimalCondition;
import enums.AnimalType;
import enums.EquipmentType;
import enums.RiskLevel;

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

    // Called only by RescueIncident, so both ends of the association stay consistent.
    // synchronized: several threads may add incidents for the same reporter at once
    synchronized void addIncident(RescueIncident incident) {
        if (!incidents.contains(incident)) {
            incidents.add(incident);
        }
    }

    public boolean isStaffMember() { return staffMember; }
    public synchronized List<RescueIncident> getIncidents() { return new ArrayList<>(incidents); }

    @Override
    public String getRole() {
        return staffMember ? "Staff reporter" : "Public reporter";
    }
}