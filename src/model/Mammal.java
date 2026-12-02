
package model;

import enums.AnimalCondition;
import enums.AnimalType;
import enums.RescueSkill;

import java.util.List;

public class Mammal extends Animal {

    // Constructor
    Mammal(AnimalCondition condition) {
        super(AnimalType.MAMMAL, condition);
    }

    // Defines the risk weight for mammals
    @Override
    public int getRiskWeight() {
        return 3;
    }

    // Returns the skills required for mammal rescue
    @Override
    public List<RescueSkill> getRequiredSkills() {
        return List.of(RescueSkill.MAMMAL_HANDLING);
    }
}
