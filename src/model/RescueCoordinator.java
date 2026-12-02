
package model;

public class RescueCoordinator extends Person {

    // Unique identification for the coordinator
    private String staffId;

    // Constructor
    public RescueCoordinator(String name, String phone, String email,
                             String staffId) {

        // Initialise attributes inherited from Person
        super(name, phone, email);

        this.staffId = staffId;
    }

    // Returns the coordinator's staff ID
    public String getStaffId() {
        return staffId;
    }

    // Implementation of the abstract method in Person
    @Override
    public String getRole() {
        return "Rescue Coordinator";
    }
}
