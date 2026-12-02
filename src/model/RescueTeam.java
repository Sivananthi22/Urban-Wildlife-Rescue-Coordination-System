
package model;

import enums.AnimalType;
import enums.EquipmentType;
import enums.RescueSkill;
import enums.TeamStatus;
import exceptions.TeamUnavailableException;

import java.util.ArrayList;
import java.util.List;

public class RescueTeam {

    private String teamId;
    private List<TeamMember> members;
    private List<Equipment> equipment;
    private List<AnimalType> animalCategories;
    private List<RescueSkill> skills;
    private TeamStatus status;
    private int maxSimultaneousIncidents;
    private int currentWorkload;

    // Constructor
    public RescueTeam(String teamId, int maxSimultaneousIncidents) {

        if (teamId == null || teamId.isBlank()) {
            throw new IllegalArgumentException("Team ID cannot be empty.");
        }

        if (maxSimultaneousIncidents <= 0) {
            throw new IllegalArgumentException(
                    "Maximum incidents must be greater than zero.");
        }

        this.teamId = teamId;
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;

        // Initialise the collections
        this.members = new ArrayList<>();
        this.equipment = new ArrayList<>();
        this.animalCategories = new ArrayList<>();
        this.skills = new ArrayList<>();

        this.status = TeamStatus.AVAILABLE;
        this.currentWorkload = 0;
    }

    // Adds a member to the team (aggregation)
    public synchronized void addMember(TeamMember member) {
        if (member != null && !members.contains(member)) {
            members.add(member);
        }
    }

    // Adds equipment to the team (aggregation)
    public synchronized void addEquipment(Equipment equipmentItem) {
        if (equipmentItem != null && !equipment.contains(equipmentItem)) {
            equipment.add(equipmentItem);
        }
    }

    // Adds an animal category the team can handle
    public synchronized void addAnimalCategory(AnimalType category) {
        if (category != null && !animalCategories.contains(category)) {
            animalCategories.add(category);
        }
    }

    // Adds a rescue skill to the team
    public synchronized void addSkill(RescueSkill skill) {
        if (skill != null && !skills.contains(skill)) {
            skills.add(skill);
        }
    }

    // Checks whether the team can handle the animal
    public synchronized boolean canHandle(Animal animal) {

        if (animal == null) {
            return false;
        }

        if (!animalCategories.contains(animal.getAnimalType())) {
            return false;
        }

        return skills.containsAll(animal.getRequiredSkills());
    }

    // Checks whether the team has all required equipment
    public synchronized boolean hasEquipment(
            List<EquipmentType> requiredEquipment) {

        if (requiredEquipment == null) {
            return false;
        }

        for (EquipmentType required : requiredEquipment) {

            boolean found = false;

            for (Equipment item : equipment) {
                if (item.getType() == required) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                return false;
            }
        }

        return true;
    }

    // Checks whether the team can accept another incident
    public synchronized boolean isAvailable() {
        return status != TeamStatus.UNAVAILABLE
                && currentWorkload < maxSimultaneousIncidents;
    }

    // Reserves a workload slot for an incident
    synchronized void reserveSlot() throws TeamUnavailableException {

        if (!isAvailable()) {
            throw new TeamUnavailableException(
                    "Team " + teamId + " is not available.");
        }

        currentWorkload++;
        status = TeamStatus.ASSIGNED;
    }

    // Releases a workload slot when an incident is completed
    synchronized void releaseSlot() {

        if (currentWorkload > 0) {
            currentWorkload--;
        }

        if (currentWorkload == 0
                && status != TeamStatus.UNAVAILABLE) {
            status = TeamStatus.AVAILABLE;
        }
    }

    // Returns the team ID
    public String getTeamId() {
        return teamId;
    }

    // Returns the team's current status
    public synchronized TeamStatus getStatus() {
        return status;
    }

    // Updates the team's availability status
    public synchronized void setStatus(TeamStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Team status cannot be null.");
        }

        this.status = status;
    }

    // Returns the current workload
    public synchronized int getCurrentWorkload() {
        return currentWorkload;
    }

    // Returns the maximum workload
    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }

    // Returns a copy of the team members
    public synchronized List<TeamMember> getMembers() {
        return new ArrayList<>(members);
    }

    // Returns a copy of the equipment list
    public synchronized List<Equipment> getEquipment() {
        return new ArrayList<>(equipment);
    }

    // Returns a copy of the supported animal categories
    public synchronized List<AnimalType> getAnimalCategories() {
        return new ArrayList<>(animalCategories);
    }

    // Returns a copy of the team's skills
    public synchronized List<RescueSkill> getSkills() {
        return new ArrayList<>(skills);
    }
}
