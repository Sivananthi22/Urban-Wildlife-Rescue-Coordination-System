package management;

import enums.AnimalType;
import enums.RescueSkill;
import exceptions.InvalidTeamException;
import exceptions.RescueSystemException;
import model.Equipment;
import model.RescueTeam;
import model.TeamMember;
import validation.TeamRequest;
import validation.TeamValidator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Holds all the rescue teams.
// Composition: TeamManager *-- RescueTeam
public class TeamManager {

    private List<RescueTeam> teams = new ArrayList<>();
    private TeamValidator validator;

    public TeamManager(TeamValidator validator) {
        this.validator = validator;
    }

    // Register Rescue Team: validate, create the team and store it
    public synchronized RescueTeam registerTeam(TeamRequest request)
            throws RescueSystemException {

        // Validate team details
        validator.validate(request);

        String teamId = request.getTeamId().trim();

        // Check whether the team ID already exists
        if (exists(teamId)) {
            throw new InvalidTeamException(
                    "Team ID " + teamId + " is already used.");
        }

        // Parse team members
        List<TeamMember> members =
                validator.parseMembers(request.getMembers());

        // Check for duplicate member IDs
        Set<String> memberIds = new HashSet<>();

        for (TeamMember member : members) {

            String memberId =
                    member.getMemberId().trim().toUpperCase();

            // Check against existing teams
            if (memberIdExists(memberId)) {
                throw new InvalidTeamException(
                        "Member ID " + memberId
                                + " is already registered in another team.");
            }

            // Check for duplicates within the current registration
            if (!memberIds.add(memberId)) {
                throw new InvalidTeamException(
                        "Duplicate member ID found: " + memberId);
            }
        }

        // Create the rescue team
        RescueTeam team = new RescueTeam(
                teamId,
                validator.parseMaxIncidents(request.getMaxIncidents())
        );

        team.setStatus(validator.parseStatus(request.getStatus()));

        for (AnimalType category :
                validator.parseAnimalCategories(request.getAnimalCategories())) {
            team.addAnimalCategory(category);
        }

        for (RescueSkill skill :
                validator.parseSkills(request.getSkills())) {
            team.addSkill(skill);
        }

        // Aggregation: equipment and members are created outside the team
        for (Equipment item :
                validator.parseEquipment(request.getEquipment())) {
            team.addEquipment(item);
        }

        for (TeamMember member : members) {
            team.addMember(member);
        }

        teams.add(team);

        return team;
    }

    // Checks whether a member ID is already registered in any team
    public synchronized boolean memberIdExists(String memberId) {

        for (RescueTeam team : teams) {

            for (TeamMember member : team.getMembers()) {

                if (member.getMemberId().equalsIgnoreCase(memberId)) {
                    return true;
                }
            }
        }

        return false;
    }

    public synchronized boolean exists(String teamId) {

        for (RescueTeam team : teams) {

            if (team.getTeamId().equalsIgnoreCase(teamId.trim())) {
                return true;
            }
        }

        return false;
    }

    public synchronized RescueTeam findById(String teamId)
            throws InvalidTeamException {

        for (RescueTeam team : teams) {

            if (team.getTeamId().equalsIgnoreCase(teamId.trim())) {
                return team;
            }
        }

        throw new InvalidTeamException(
                "Team " + teamId + " was not found");
    }

    // A copy, so no other class can change the list directly
    public synchronized List<RescueTeam> getTeams() {
        return new ArrayList<>(teams);
    }
}