
package validation;

import enums.AnimalCondition;
import enums.AnimalType;
import enums.EquipmentType;
import enums.IncidentStatus;
import enums.PriorityLevel;
import enums.RiskLevel;
import exceptions.InvalidAnimalTypeException;
import exceptions.InvalidIncidentDataException;
import exceptions.InvalidPriorityException;
import exceptions.MissingLocationException;
import exceptions.RescueSystemException;

import java.util.ArrayList;
import java.util.List;

// Validates incident details before an incident is created.
// Implements Validator<IncidentRequest> to provide a standard validation method.
public class IncidentValidator implements Validator<IncidentRequest> {

    /*
     * Checks all incident fields and returns every validation error.
     * Unlike the old validate() method, this does not stop after the first error.
     */
    public List<String> validateAll(IncidentRequest request) {

        List<String> errors = new ArrayList<>();

        // Check whether an incident request was provided.
        if (request == null) {
            errors.add("No incident details were given.");
            return errors;
        }

        // Validate reporter information separately so all reporter errors are shown.
        checkReporter(request, errors);

        // Validate animal type.
        try {
            parseAnimalType(request.getAnimalType());
        } catch (RescueSystemException e) {
            errors.add(e.getMessage());
        }

        // Validate animal condition.
        try {
            parseCondition(request.getCondition());
        } catch (RescueSystemException e) {
            errors.add(e.getMessage());
        }

        // Validate approximate location.
        try {
            checkLocation(request.getAddress());
        } catch (RescueSystemException e) {
            errors.add(e.getMessage());
        }

        // Validate location/environmental risk.
        try {
            parseRiskLevel(request.getRiskLevel());
        } catch (RescueSystemException e) {
            errors.add(e.getMessage());
        }

        // Validate the number of animals.
        try {
            parseNumberOfAnimals(request.getNumberOfAnimals());
        } catch (RescueSystemException e) {
            errors.add(e.getMessage());
        }

        // Validate immediate danger.
        try {
            parseImmediateDanger(request.getImmediateDanger());
        } catch (RescueSystemException e) {
            errors.add(e.getMessage());
        }

        // Validate whether the reporter is staff or a member of the public.
        try {
            parseStaffMember(request.getStaffMember());
        } catch (RescueSystemException e) {
            errors.add(e.getMessage());
        }

        // Validate equipment. An empty equipment field is allowed.
        try {
            parseEquipment(request.getRequiredEquipment());
        } catch (RescueSystemException e) {
            errors.add(e.getMessage());
        }

        return errors;
    }

    /*
     * Keeps compatibility with the existing Validator interface.
     * Other classes can still call validate(request).
     * If errors exist, they are combined into one exception message.
     */
    @Override
    public void validate(IncidentRequest request) throws RescueSystemException {

        List<String> errors = validateAll(request);

        if (!errors.isEmpty()) {
            String message = "Incident details are invalid:"
                    + System.lineSeparator()
                    + String.join(System.lineSeparator(), errors);

            throw new InvalidIncidentDataException(message);
        }
    }

    // Checks reporter details without stopping at the first invalid field.
    private void checkReporter(IncidentRequest request, List<String> errors) {

        // Reporter name is compulsory.
        if (isBlank(request.getReporterName())) {
            errors.add("Reporter name is missing.");
        }

        // Phone must contain 9 to 12 digits, with an optional leading +.
        String phone = request.getReporterPhone() == null
                ? "" : request.getReporterPhone().trim();

        if (!phone.matches("\\+?[0-9]{9,12}")) {
            errors.add("Invalid phone number: " + phone
                    + " (enter 9 to 12 digits, optionally starting with +).");
        }

        // Basic email format validation.
        String email = request.getReporterEmail() == null
                ? "" : request.getReporterEmail().trim();

        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            errors.add("Invalid email address: " + email + ".");
        }
    }

    // Converts the entered animal type into its corresponding enum value.
    public AnimalType parseAnimalType(String text)
            throws InvalidAnimalTypeException {

        try {
            return AnimalType.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidAnimalTypeException(
                    "Invalid animal type: " + text
                            + " (use bird, reptile or mammal)");
        }
    }

    // Converts the entered condition into an AnimalCondition enum value.
    public AnimalCondition parseCondition(String text)
            throws InvalidPriorityException {

        try {
            return AnimalCondition.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidPriorityException(
                    "Invalid condition: " + text
                            + " (use injured, trapped, displaced or abandoned)");
        }
    }

    // Validates the environmental risk level.
    public RiskLevel parseRiskLevel(String text)
            throws InvalidPriorityException {

        try {
            return RiskLevel.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidPriorityException(
                    "Invalid location risk: " + text
                            + " (use low, medium or high)");
        }
    }

    // Validates a priority level when reading existing incident data.
    public PriorityLevel parsePriorityLevel(String text)
            throws InvalidPriorityException {

        try {
            return PriorityLevel.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidPriorityException(
                    "Invalid priority level: " + text);
        }
    }

    // Validates an incident status.
    public IncidentStatus parseStatus(String text)
            throws InvalidIncidentDataException {

        try {
            return IncidentStatus.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidIncidentDataException(
                    "Invalid status: " + text);
        }
    }

    // An incident must have an approximate location.
    public void checkLocation(String address)
            throws MissingLocationException {

        if (isBlank(address)) {
            throw new MissingLocationException(
                    "The approximate location is missing.");
        }
    }

    // The animal count must be a whole number greater than zero.
    public int parseNumberOfAnimals(String text)
            throws InvalidIncidentDataException {

        try {
            int number = Integer.parseInt(
                    text == null ? "" : text.trim());

            if (number <= 0) {
                throw new InvalidIncidentDataException(
                        "Number of animals must be at least 1.");
            }

            return number;

        } catch (NumberFormatException e) {
            throw new InvalidIncidentDataException(
                    "Number of animals must be a valid whole number: " + text);
        }
    }

    // Accepts yes/no for immediate danger.
    public boolean parseImmediateDanger(String text)
            throws InvalidIncidentDataException {

        String value = normalise(text);

        if (value.equals("YES") || value.equals("TRUE")) {
            return true;
        }

        if (value.equals("NO") || value.equals("FALSE")) {
            return false;
        }

        throw new InvalidIncidentDataException(
                "Immediate danger must be yes or no: " + text);
    }

    // Converts staff/public into a boolean value used by the Reporter class.
    public boolean parseStaffMember(String text)
            throws InvalidIncidentDataException {

        String value = normalise(text);

        if (value.equals("YES") || value.equals("TRUE")
                || value.equals("STAFF")) {
            return true;
        }

        if (value.equals("NO") || value.equals("FALSE")
                || value.equals("PUBLIC")) {
            return false;
        }

        throw new InvalidIncidentDataException(
                "Reporter type must be staff or public: " + text);
    }

    /*
     * Equipment is optional.
     * Multiple equipment types must be separated by semicolons.
     * Example: CLIMBING_EQUIPMENT;ANIMAL_CARRIER
     */
    public List<EquipmentType> parseEquipment(String text)
            throws InvalidIncidentDataException {

        List<EquipmentType> result = new ArrayList<>();

        // An empty equipment field means no special equipment is required.
        if (isBlank(text)) {
            return result;
        }

        for (String part : text.split(";")) {

            if (isBlank(part)) {
                continue;
            }

            try {
                result.add(EquipmentType.valueOf(normalise(part)));
            } catch (IllegalArgumentException e) {
                throw new InvalidIncidentDataException(
                        "Invalid equipment type: " + part.trim());
            }
        }

        return result;
    }

    // Checks whether a required text field is empty or contains only spaces.
    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    // Makes enum input case-insensitive and accepts spaces as underscores.
    // Example: "Climbing Equipment" becomes "CLIMBING_EQUIPMENT".
    private String normalise(String text) {
        return text == null
                ? ""
                : text.trim().toUpperCase().replace(' ', '_');
    }
}
