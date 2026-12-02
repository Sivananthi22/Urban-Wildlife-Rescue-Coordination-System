
package model;

public class TeamMember extends Person {

    // Unique identification and rescue expertise
    private String memberId;
    private String specialty;

    // Constructor
    public TeamMember(String name, String phone, String email,
                      String memberId, String specialty) {

        // Initialise inherited attributes
        super(name, phone, email);

        this.memberId = memberId;
        this.specialty = specialty;
    }

    // Returns the member's ID
    public String getMemberId() {
        return memberId;
    }

    // Returns the member's rescue specialty
    public String getSpecialty() {
        return specialty;
    }

    // Implementation of the abstract method in Person
    @Override
    public String getRole() {
        return "Rescue Team Member";
    }
}
