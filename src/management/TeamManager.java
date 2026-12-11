package management;

import enums.AnimalType;
import enums.RescueSkill;
import enums.TeamStatus;
import exceptions.InvalidTeamException;
import exceptions.RescueSystemException;
import model.Equipment;
import model.RescueTeam;
import model.TeamMember;
import validation.TeamRequest;
import validation.TeamValidator;

import java.util.ArrayList;
import java.util.List;

// Holds all the rescue teams.
// Composition: TeamManager *-- RescueTeam (the teams are created inside registerTeam and kept in the list)
public class TeamManager {
    private List<RescueTeam> teams = new ArrayList<>();
    private TeamValidator validator;

    public TeamManager(TeamValidator validator) {
        this.validator = validator;
    }

    // Register Rescue Team: validate, create the team and store it
    public synchronized RescueTeam registerTeam(TeamRequest request) throws RescueSystemException {
        validator.validate(request);                                       // Validate Team Details

        String teamId = request.getTeamId().trim();
        if (exists(teamId)) {
            throw new InvalidTeamException("Team ID " + teamId + " is already used");
        }
        RescueTeam team = new RescueTeam(teamId, validator.parseMaxIncidents(request.getMaxIncidents()));
        team.setStatus(validator.parseStatus(request.getStatus()));
        for (AnimalType category : validator.parseAnimalCategories(request.getAnimalCategories())) {
            team.addAnimalCategory(category);
        }
        for (RescueSkill skill : validator.parseSkills(request.getSkills())) {
            team.addSkill(skill);
        }
        // Aggregation: members and equipment are created outside the team and passed in
        for (Equipment item : validator.parseEquipment(request.getEquipment())) {
            team.addEquipment(item);
        }
        for (TeamMember member : validator.parseMembers(request.getMembers())) {
            team.addMember(member);
        }
        teams.add(team);
        return team;
    }

    public synchronized boolean exists(String teamId) {
        for (RescueTeam team : teams) {
            if (team.getTeamId().equalsIgnoreCase(teamId.trim())) {
                return true;
            }
        }
        return false;
    }

    public synchronized RescueTeam findById(String teamId) throws InvalidTeamException {
        for (RescueTeam team : teams) {
            if (team.getTeamId().equalsIgnoreCase(teamId.trim())) {
                return team;
            }
        }
        throw new InvalidTeamException("Team " + teamId + " was not found");
    }

    // A copy, so no other class can change the list directly
    public synchronized List<RescueTeam> getTeams() {
        return new ArrayList<>(teams);
    }
}
