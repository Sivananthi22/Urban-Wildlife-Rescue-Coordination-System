package validation;

// The details of an incident exactly as they were typed or read from a file.
// Everything is text, so the validator can check each detail.
public class IncidentRequest {
    private String reporterName;
    private String reporterPhone;
    private String reporterEmail;
    private String staffMember;
    private String animalType;
    private String condition;
    private String address;
    private String riskLevel;
    private String numberOfAnimals;
    private String immediateDanger;
    private String requiredEquipment;

    public IncidentRequest(String reporterName, String reporterPhone, String reporterEmail,
                           String staffMember, String animalType, String condition,
                           String address, String riskLevel, String numberOfAnimals,
                           String immediateDanger, String requiredEquipment) {
        this.reporterName = reporterName;
        this.reporterPhone = reporterPhone;
        this.reporterEmail = reporterEmail;
        this.staffMember = staffMember;
        this.animalType = animalType;
        this.condition = condition;
        this.address = address;
        this.riskLevel = riskLevel;
        this.numberOfAnimals = numberOfAnimals;
        this.immediateDanger = immediateDanger;
        this.requiredEquipment = requiredEquipment;
    }

    public String getReporterName() { return reporterName; }
    public String getReporterPhone() { return reporterPhone; }
    public String getReporterEmail() { return reporterEmail; }
    public String getStaffMember() { return staffMember; }
    public String getAnimalType() { return animalType; }
    public String getCondition() { return condition; }
    public String getAddress() { return address; }
    public String getRiskLevel() { return riskLevel; }
    public String getNumberOfAnimals() { return numberOfAnimals; }
    public String getImmediateDanger() { return immediateDanger; }
    public String getRequiredEquipment() { return requiredEquipment; }
}
