package validation;

// The details of a rescue team exactly as they were typed or read from a file.
// Lists are written as text separated by semicolons.
public class TeamRequest {
    private String teamId;
    private String maxIncidents;
    private String status;
    private String animalCategories;    // BIRD;MAMMAL
    private String skills;              // BIRD_HANDLING;CLIMBING
    private String equipment;           // Ladder:CLIMBING_EQUIPMENT;Cage:ANIMAL_CARRIER
    private String members;             // M01:Kamal:0771111111:kamal@mail.com:Bird rescue

    public TeamRequest(String teamId, String maxIncidents, String status, String animalCategories,
                       String skills, String equipment, String members) {
        this.teamId = teamId;
        this.maxIncidents = maxIncidents;
        this.status = status;
        this.animalCategories = animalCategories;
        this.skills = skills;
        this.equipment = equipment;
        this.members = members;
    }

    public String getTeamId() { return teamId; }
    public String getMaxIncidents() { return maxIncidents; }
    public String getStatus() { return status; }
    public String getAnimalCategories() { return animalCategories; }
    public String getSkills() { return skills; }
    public String getEquipment() { return equipment; }
    public String getMembers() { return members; }
}
