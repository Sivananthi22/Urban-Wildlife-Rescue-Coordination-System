
package model;

import enums.RiskLevel;

public class Location {

    // Location details
    private String address;
    private RiskLevel riskLevel;

    // Package-private constructor
    // RescueIncident creates this object
    Location(String address, RiskLevel riskLevel) {
        this.address = address;
        this.riskLevel = riskLevel;
    }

    // Returns the incident address
    public String getAddress() {
        return address;
    }

    // Returns the environmental risk level
    public RiskLevel getRiskLevel() {
        return riskLevel;
    }
}
