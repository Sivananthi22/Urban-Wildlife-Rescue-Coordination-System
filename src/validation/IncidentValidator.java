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

// Validate Incident Details. Realization: implements Validator.
// The parse methods check one detail and give back the value, so they are used again after validate().
// It keeps no data, so many threads can use the same object at the same time.
public class IncidentValidator implements Validator<IncidentRequest> {

    @Override
    public void validate(IncidentRequest request) throws RescueSystemException {
        if (request == null) {
            throw new InvalidIncidentDataException("No incident details were given");
        }
        checkReporter(request);
        parseAnimalType(request.getAnimalType());
        parseCondition(request.getCondition());
        checkLocation(request.getAddress());
        parseRiskLevel(request.getRiskLevel());
        parseNumberOfAnimals(request.getNumberOfAnimals());
        parseImmediateDanger(request.getImmediateDanger());
        parseStaffMember(request.getStaffMember());
        parseEquipment(request.getRequiredEquipment());
    }

    private void checkReporter(IncidentRequest request) throws InvalidIncidentDataException {
        if (isBlank(request.getReporterName())) {
            throw new InvalidIncidentDataException("Reporter name is missing");
        }
        String phone = request.getReporterPhone() == null ? "" : request.getReporterPhone().trim();
        if (!phone.matches("\\+?[0-9]{9,12}")) {
            throw new InvalidIncidentDataException("Invalid phone number: " + phone);
        }
        String email = request.getReporterEmail() == null ? "" : request.getReporterEmail().trim();
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new InvalidIncidentDataException("Invalid email address: " + email);
        }
    }

    public AnimalType parseAnimalType(String text) throws InvalidAnimalTypeException {
        try {
            return AnimalType.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidAnimalTypeException("Invalid animal type: " + text
                    + " (use bird, reptile or mammal)");
        }
    }

    public AnimalCondition parseCondition(String text) throws InvalidPriorityException {
        try {
            return AnimalCondition.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidPriorityException("Invalid condition: " + text
                    + " (use injured, trapped, displaced or abandoned)");
        }
    }

    public RiskLevel parseRiskLevel(String text) throws InvalidPriorityException {
        try {
            return RiskLevel.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidPriorityException("Invalid location risk: " + text
                    + " (use low, medium or high)");
        }
    }

    public PriorityLevel parsePriorityLevel(String text) throws InvalidPriorityException {
        try {
            return PriorityLevel.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidPriorityException("Invalid priority level: " + text);
        }
    }

    public IncidentStatus parseStatus(String text) throws InvalidIncidentDataException {
        try {
            return IncidentStatus.valueOf(normalise(text));
        } catch (IllegalArgumentException e) {
            throw new InvalidIncidentDataException("Invalid status: " + text);
        }
    }

    public void checkLocation(String address) throws MissingLocationException {
        if (isBlank(address)) {
            throw new MissingLocationException("The location is missing");
        }
    }

    public int parseNumberOfAnimals(String text) throws InvalidIncidentDataException {
        try {
            int number = Integer.parseInt(text == null ? "" : text.trim());
            if (number <= 0) {
                throw new InvalidIncidentDataException("Number of animals must be at least 1");
            }
            return number;
        } catch (NumberFormatException e) {
            throw new InvalidIncidentDataException("Number of animals is not a whole number: " + text);
        }
    }

    public boolean parseImmediateDanger(String text) throws InvalidIncidentDataException {
        String value = normalise(text);
        if (value.equals("YES") || value.equals("TRUE")) {
            return true;
        }
        if (value.equals("NO") || value.equals("FALSE")) {
            return false;
        }
        throw new InvalidIncidentDataException("Immediate danger must be yes or no: " + text);
    }

    public boolean parseStaffMember(String text) throws InvalidIncidentDataException {
        String value = normalise(text);
        if (value.equals("YES") || value.equals("TRUE") || value.equals("STAFF")) {
            return true;
        }
        if (value.equals("NO") || value.equals("FALSE") || value.equals("PUBLIC")) {
            return false;
        }
        throw new InvalidIncidentDataException("Reporter type must be staff or public: " + text);
    }

    // Equipment is written as a list separated by semicolons, for example CLIMBING_EQUIPMENT;ANIMAL_CARRIER
    public List<EquipmentType> parseEquipment(String text) throws InvalidIncidentDataException {
        List<EquipmentType> result = new ArrayList<>();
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
                throw new InvalidIncidentDataException("Invalid equipment type: " + part.trim());
            }
        }
        return result;
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    // "Climbing equipment" and "climbing_equipment" both become CLIMBING_EQUIPMENT
    private String normalise(String text) {
        return text == null ? "" : text.trim().toUpperCase().replace(' ', '_');
    }
}
