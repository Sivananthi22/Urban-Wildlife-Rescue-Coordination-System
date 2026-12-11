package validation;

import enums.AnimalType;
import enums.EquipmentType;
import enums.RescueSkill;
import enums.TeamStatus;
import exceptions.InvalidTeamException;
import exceptions.RescueSystemException;
import model.Equipment;
import model.TeamMember;

import java.util.ArrayList;
import java.util.List;

// Validate Team Details. Realization: implements Validator.
// The parse methods check one detail and give back the value, so they are used again after validate().
public class TeamValidator implements Validator<TeamRequest> {

    @Override
    public void validate(TeamRequest request) throws RescueSystemException {
        if (request == null) {
            throw new InvalidTeamException("No team details were given");
        }
        if (isBlank(request.getTeamId())) {
            throw new InvalidTeamException("Team ID is missing");
        }
        parseMaxIncidents(request.getMaxIncidents());
        parseStatus(request.getStatus());
        if (parseAnimalCategories(request.getAnimalCategories()).isEmpty()) {
            throw new InvalidTeamException("The team must handle at least one animal category");
        }
        parseSkills(request.getSkills());
        parseEquipment(request.getEquipment());
        if (parseMembers(request.getMembers()).isEmpty()) {
            throw new InvalidTeamException("The team must have at least one member");
        }
    }

    public int parseMaxIncidents(String text) throws InvalidTeamException {
        try {
            int number = Integer.parseInt(text == null ? "" : text.trim());
            if (number <= 0) {
                throw new InvalidTeamException("Maximum number of incidents must be at least 1");
            }
            return number;
        } catch (NumberFormatException e) {
            throw new InvalidTeamException("Maximum number of incidents is not a whole number: " + text);
        }
    }

    public TeamStatus parseStatus(String text) throws InvalidTeamException {
        try {
            return TeamStatus.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidTeamException("Invalid team status: " + text
                    + " (use available, assigned or unavailable)");
        }
    }

    public List<AnimalType> parseAnimalCategories(String text) throws InvalidTeamException {
        List<AnimalType> result = new ArrayList<>();
        for (String part : split(text)) {
            try {
                result.add(AnimalType.valueOf(normalise(part)));
            } catch (IllegalArgumentException e) {
                throw new InvalidTeamException("Invalid animal category: " + part);
            }
        }
        return result;
    }

    public List<RescueSkill> parseSkills(String text) throws InvalidTeamException {
        List<RescueSkill> result = new ArrayList<>();
        for (String part : split(text)) {
            try {
                result.add(RescueSkill.valueOf(normalise(part)));
            } catch (IllegalArgumentException e) {
                throw new InvalidTeamException("Invalid rescue skill: " + part);
            }
        }
        return result;
    }

    // Each item is written as Name:TYPE
    public List<Equipment> parseEquipment(String text) throws InvalidTeamException {
        List<Equipment> result = new ArrayList<>();
        for (String part : split(text)) {
            String[] fields = part.split(":");
            if (fields.length != 2 || isBlank(fields[0])) {
                throw new InvalidTeamException("Invalid equipment (use Name:TYPE): " + part);
            }
            try {
                result.add(new Equipment(fields[0].trim(), EquipmentType.valueOf(normalise(fields[1]))));
            } catch (IllegalArgumentException e) {
                throw new InvalidTeamException("Invalid equipment type: " + fields[1].trim());
            }
        }
        return result;
    }

    // Each member is written as ID:Name:Phone:Email:Specialty
    public List<TeamMember> parseMembers(String text) throws InvalidTeamException {
        List<TeamMember> result = new ArrayList<>();
        for (String part : split(text)) {
            String[] fields = part.split(":");
            if (fields.length != 5 || isBlank(fields[0]) || isBlank(fields[1])) {
                throw new InvalidTeamException("Invalid member (use ID:Name:Phone:Email:Specialty): " + part);
            }
            result.add(new TeamMember(fields[1].trim(), fields[2].trim(), fields[3].trim(),
                    fields[0].trim(), fields[4].trim()));
        }
        return result;
    }

    private List<String> split(String text) {
        List<String> parts = new ArrayList<>();
        if (isBlank(text)) {
            return parts;
        }
        for (String part : text.split(";")) {
            if (!isBlank(part)) {
                parts.add(part.trim());
            }
        }
        return parts;
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private String normalise(String text) {
        return text == null ? "" : text.trim().toUpperCase().replace(' ', '_');
    }
}
