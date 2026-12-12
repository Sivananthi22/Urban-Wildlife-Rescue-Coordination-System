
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Validates incident details before an incident is created.
// Implements Validator<IncidentRequest> to provide a standard validation method.
public class IncidentValidator implements Validator<IncidentRequest> {

    /*
     * Validates every field and returns errors using field names as keys.
     *
     * LinkedHashMap keeps errors in the same order as the form fields.
     * This allows Main.java to identify and re-request only incorrect fields.
     */
    public Map<String, String> validateFields(IncidentRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        // Check whether an incident request was provided.
        if (request == null) {
            errors.put("all", "No incident details were given.");
            return errors;
        }

        // Validate reporter information.
        checkReporter(request, errors);

        // Validate animal type.
        try {
            parseAnimalType(request.getAnimalType());
        } catch (RescueSystemException e) {
            errors.put("animalType", e.getMessage());
        }

        // Validate animal condition.
        try {
            parseCondition(request.getCondition());
        } catch (RescueSystemException e) {
            errors.put("condition", e.getMessage());
        }

        // Validate approximate location.
        try {
            checkLocation(request.getAddress());
        } catch (RescueSystemException e) {
            errors.put("address", e.getMessage());
        }

        // Validate location/environmental risk.
        try {
            parseRiskLevel(request.getRiskLevel());
        } catch (RescueSystemException e) {
            errors.put("riskLevel", e.getMessage());
        }

        // Validate the number of animals.
        try {
            parseNumberOfAnimals(request.getNumberOfAnimals());
        } catch (RescueSystemException e) {
            errors.put("numberOfAnimals", e.getMessage());
        }

        // Validate immediate danger.
        try {
            parseImmediateDanger(request.getImmediateDanger());
        } catch (RescueSystemException e) {
            errors.put("immediateDanger", e.getMessage());
        }

        // Validate whether the reporter is staff or a member of the public.
        try {
            parseStaffMember(request.getStaffMember());
        } catch (RescueSystemException e) {
            errors.put("staffMember", e.getMessage());
        }

        // Validate required equipment.
        // An empty equipment field is allowed.
        try {
            parseEquipment(request.getRequiredEquipment());
        } catch (RescueSystemException e) {
            errors.put("requiredEquipment", e.getMessage());
        }

        return errors;
    }

    /*
     * Validates all fields and returns only the error messages.
     * This method is useful when another class needs a simple list of errors.
     */
    public List<String> validateAll(IncidentRequest request) {

        Map<String, String> fieldErrors = validateFields(request);

        return new ArrayList<>(fieldErrors.values());
    }

    /*
     * Implements the Validator interface.
     * If any validation errors exist, they are combined into one exception.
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

    /*
     * Checks reporter information separately.
     * Errors are stored against their corresponding field names.
     */
    private void checkReporter(
            IncidentRequest request,
            Map<String, String> errors) {

        // Reporter name is compulsory.
        if (isBlank(request.getReporterName())) {
            errors.put("reporterName", "Reporter name is required.");
        }

        // Phone number must use international format.
        // Example: +94775879309 or +447911123456.
// Accept Sri Lankan local numbers and international phone numbers.
        String phone = request.getReporterPhone() == null
                ? "" : request.getReporterPhone().trim();

        if (!phone.matches("^(?:0[0-9]{9}|\\+[1-9][0-9]{7,14})$")) {

            errors.put(
                    "reporterPhone",
                    "Enter a valid phone number. Use 10 digits for a Sri Lankan number "
                            + "or international format with country code, e.g. +94775879309."
            );
        }

        // Check the basic email address format.
        String email = request.getReporterEmail() == null
                ? "" : request.getReporterEmail().trim();

        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {

            errors.put(
                    "reporterEmail",
                    "Invalid email address. Please enter a valid email."
            );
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
                            + " (use bird, reptile or mammal)"
            );
        }
    }

    // Converts the entered condition into an AnimalCondition enum value.
    public AnimalCondition parseCondition(String text)
            throws InvalidIncidentDataException {

        try {
            return AnimalCondition.valueOf(normalise(text));

        } catch (IllegalArgumentException e) {

            throw new InvalidIncidentDataException(
                    "Invalid condition: " + text
                            + " (use injured, trapped, displaced or abandoned)"
            );
        }
    }

    // Validates the environmental risk level.
    public RiskLevel parseRiskLevel(String text)
            throws InvalidIncidentDataException {

        try {
            return RiskLevel.valueOf(normalise(text));

        } catch (IllegalArgumentException e) {

            throw new InvalidIncidentDataException(
                    "Invalid location risk: " + text
                            + " (use low, medium or high)"
            );
        }
    }

    // Validates a priority level when reading existing incident data.
    public PriorityLevel parsePriorityLevel(String text)
            throws InvalidPriorityException {

        try {
            return PriorityLevel.valueOf(normalise(text));

        } catch (IllegalArgumentException e) {

            throw new InvalidPriorityException(
                    "Invalid priority level: " + text
            );
        }
    }

    // Validates an incident status.
    public IncidentStatus parseStatus(String text)
            throws InvalidIncidentDataException {

        try {
            return IncidentStatus.valueOf(normalise(text));

        } catch (IllegalArgumentException e) {

            throw new InvalidIncidentDataException(
                    "Invalid status: " + text
            );
        }
    }

    // An incident must have an approximate location.
    public void checkLocation(String address)
            throws MissingLocationException {

        if (isBlank(address)) {

            throw new MissingLocationException(
                    "The approximate location is missing."
            );
        }
    }

    // The animal count must be a whole number greater than zero.
    public int parseNumberOfAnimals(String text)
            throws InvalidIncidentDataException {

        try {
            int number = Integer.parseInt(
                    text == null ? "" : text.trim()
            );

            if (number <= 0) {

                throw new InvalidIncidentDataException(
                        "Number of animals must be at least 1."
                );
            }

            return number;

        } catch (NumberFormatException e) {

            throw new InvalidIncidentDataException(
                    "Number of animals must be a valid whole number: " + text
            );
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
                "Immediate danger must be yes or no: " + text
        );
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
                "Reporter type must be staff or public: " + text
        );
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
                result.add(
                        EquipmentType.valueOf(normalise(part))
                );

            } catch (IllegalArgumentException e) {

                throw new InvalidIncidentDataException(
                        "Invalid equipment type: " + part.trim()
                );
            }
        }

        return result;
    }

    // Checks whether a required text field is empty or contains only spaces.
    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    /*
     * Makes enum input case-insensitive and accepts spaces as underscores.
     * Example: "Climbing Equipment" becomes "CLIMBING_EQUIPMENT".
     */
    private String normalise(String text) {

        return text == null
                ? ""
                : text.trim().toUpperCase().replace(' ', '_');
    }
}
