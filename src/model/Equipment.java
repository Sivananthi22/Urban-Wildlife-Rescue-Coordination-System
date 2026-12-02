
package model;

import enums.EquipmentType;

public class Equipment {

    // Equipment details
    private String name;
    private EquipmentType type;

    // Constructor
    public Equipment(String name, EquipmentType type) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Equipment name cannot be empty.");
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Equipment type cannot be null.");
        }

        this.name = name;
        this.type = type;
    }

    // Returns the equipment name
    public String getName() {
        return name;
    }

    // Returns the equipment type
    public EquipmentType getType() {
        return type;
    }
}
