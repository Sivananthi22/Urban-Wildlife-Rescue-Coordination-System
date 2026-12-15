package validation;

import enums.AnimalType;
import enums.EquipmentType;
import enums.RescueSkill;
import enums.TeamStatus;
import model.Equipment;
import model.TeamMember;
import exceptions.InvalidTeamException;
import exceptions.RescueSystemException;

import java.util.ArrayList;
import java.util.List;

public class TeamValidator implements Validator<TeamRequest> {

    @Override
    public void validate(TeamRequest request) throws RescueSystemException {

        if (request == null) {
            throw new InvalidTeamException("No team details were provided.");
        }

        validateTeamId(request.getTeamId());

        parseMaxIncidents(request.getMaxIncidents());
        parseStatus(request.getStatus());

        if (parseAnimalCategories(request.getAnimalCategories()).isEmpty()) {
            throw new InvalidTeamException(
                    "At least one animal category must be provided.");
        }

        parseSkills(request.getSkills());
        parseEquipment(request.getEquipment());

        if (parseMembers(request.getMembers()).isEmpty()) {
            throw new InvalidTeamException(
                    "At least one team member must be provided.");
        }
    }

    // Checks whether a value is null, empty or contains only spaces
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    // Validates the team ID format
    public void validateTeamId(String value) throws InvalidTeamException {

        if (isBlank(value)) {
            throw new InvalidTeamException("Team ID is required.");
        }

        if (!value.trim().matches("(?i)TM\\d{3}")) {
            throw new InvalidTeamException(
                    "Invalid Team ID. Use the format TM001.");
        }
    }

    // Validates and converts the maximum incident capacity
    public int parseMaxIncidents(String value) throws InvalidTeamException {

        if (isBlank(value)) {
            throw new InvalidTeamException(
                    "Maximum incident capacity is required.");
        }

        try {
            int maxIncidents = Integer.parseInt(value.trim());

            if (maxIncidents <= 0) {
                throw new InvalidTeamException(
                        "Maximum incident capacity must be greater than zero.");
            }

            return maxIncidents;

        } catch (NumberFormatException e) {
            throw new InvalidTeamException(
                    "Maximum incident capacity must be a valid whole number.");
        }
    }

    // Validates and converts the team status
    public TeamStatus parseStatus(String value) throws InvalidTeamException {

        if (isBlank(value)) {
            throw new InvalidTeamException("Team status is required.");
        }

        try {
            return TeamStatus.valueOf(normalise(value));

        } catch (IllegalArgumentException e) {
            throw new InvalidTeamException(
                    "Invalid team status. Use AVAILABLE, ASSIGNED or UNAVAILABLE.");
        }
    }

    // Converts the animal categories into enum values
    public List<AnimalType> parseAnimalCategories(String value)
            throws InvalidTeamException {

        List<AnimalType> categories = new ArrayList<>();

        for (String item : splitValues(value, "animal category")) {
            try {
                categories.add(AnimalType.valueOf(normalise(item)));

            } catch (IllegalArgumentException e) {
                throw new InvalidTeamException(
                        "Invalid animal category: " + item
                                + ". Use BIRD, MAMMAL or REPTILE.");
            }
        }

        return categories;
    }

    // Converts the rescue skills into enum values
    public List<RescueSkill> parseSkills(String value)
            throws InvalidTeamException {

        List<RescueSkill> skills = new ArrayList<>();

        for (String item : splitValues(value, "rescue skill")) {
            try {
                skills.add(RescueSkill.valueOf(normalise(item)));

            } catch (IllegalArgumentException e) {
                throw new InvalidTeamException(
                        "Invalid rescue skill: " + item);
            }
        }

        return skills;
    }

    // Validates and creates equipment objects
    public List<Equipment> parseEquipment(String value)
            throws InvalidTeamException {

        List<Equipment> equipmentList = new ArrayList<>();

        for (String item : splitValues(value, "equipment")) {

            String[] parts = item.split(":", -1);

            if (parts.length != 2
                    || isBlank(parts[0])
                    || isBlank(parts[1])) {

                throw new InvalidTeamException(
                        "Invalid equipment format: " + item
                                + ". Use EquipmentName:EQUIPMENT_TYPE.");
            }

            try {
                String name = parts[0].trim();
                EquipmentType type =
                        EquipmentType.valueOf(normalise(parts[1]));

                equipmentList.add(new Equipment(name, type));

            } catch (IllegalArgumentException e) {
                throw new InvalidTeamException(
                        "Invalid equipment details: " + item);
            }
        }

        return equipmentList;
    }

    // Validates and creates team member objects
    public List<TeamMember> parseMembers(String value)
            throws InvalidTeamException {

        List<TeamMember> members = new ArrayList<>();

        for (String item : splitValues(value, "team member")) {

            String[] parts = item.split(":", -1);

            if (parts.length != 5) {
                throw new InvalidTeamException(
                        "Invalid team member format. "
                                + "Please provide ID, Name, Phone, Email and Specialty.");
            }

            String memberId = parts[0].trim();
            String name = parts[1].trim();
            String phone = parts[2].trim();
            String email = parts[3].trim();
            String specialty = parts[4].trim();

            // Validate member ID
            validateMemberId(memberId);

            // Validate member name
            validateMemberName(name);

            // Validate phone number
            validateMemberPhone(phone, memberId);

            // Validate email address
            validateMemberEmail(email, memberId);

            // Validate specialty
            validateMemberSpecialty(specialty, memberId);

            members.add(new TeamMember(
                    name, phone, email, memberId, specialty));
        }

        return members;
    }

    // Validates an individual member ID
    public void validateMemberId(String memberId)
            throws InvalidTeamException {

        if (isBlank(memberId) || !memberId.trim().matches("(?i)M\\d{2,3}")) {
            throw new InvalidTeamException(
                    "Invalid member ID: " + memberId
                            + ". Use the format M001.");
        }
    }

    // Validates an individual member name
    public void validateMemberName(String name)
            throws InvalidTeamException {

        if (isBlank(name) || !name.matches("[\\p{L}][\\p{L} .'-]*")) {
            throw new InvalidTeamException(
                    "Invalid member name. Please enter a valid full name.");
        }
    }

    // Validates an individual member phone number
    public void validateMemberPhone(String phone, String memberId)
            throws InvalidTeamException {

        if (!isValidPhone(phone)) {
            throw new InvalidTeamException(
                    "Invalid phone number for member " + memberId
                            + ". Enter a valid local or international number.");
        }
    }

    // Validates an individual member email address
    public void validateMemberEmail(String email, String memberId)
            throws InvalidTeamException {

        if (!isValidEmail(email)) {
            throw new InvalidTeamException(
                    "Invalid email address for member " + memberId + ".");
        }
    }

    // Validates an individual member specialty
    public void validateMemberSpecialty(String specialty, String memberId)
            throws InvalidTeamException {

        if (isBlank(specialty)) {
            throw new InvalidTeamException(
                    "Specialty is required for member " + memberId + ".");
        }
    }

    // Checks whether a phone number follows an accepted format
    private boolean isValidPhone(String phone) {

        return phone != null
                && phone.matches("^(0\\d{9}|\\+\\d{8,15})$");
    }

    // Checks whether an email address has a valid basic format
    private boolean isValidEmail(String email) {

        return email != null
                && email.matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    // Splits multiple values using semicolons
    private List<String> splitValues(String value, String fieldName)
            throws InvalidTeamException {

        List<String> values = new ArrayList<>();

        if (isBlank(value)) {
            return values;
        }

        String[] parts = value.split(";", -1);

        for (String part : parts) {

            if (isBlank(part)) {
                throw new InvalidTeamException(
                        "An empty value was found in the " + fieldName
                                + " list. Check the separators.");
            }

            values.add(part.trim());
        }

        return values;
    }

    // Normalises enum input to uppercase with underscores
    private String normalise(String value) {
        return value.trim()
                .toUpperCase()
                .replace(" ", "_");
    }
}