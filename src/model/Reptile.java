
package model;

import enums.AnimalCondition;
import enums.AnimalType;
import enums.RescueSkill;

import java.util.List;

public class Reptile extends Animal {

    // Constructor
    Reptile(AnimalCondition condition) {
        super(AnimalType.REPTILE, condition);
    }

    // Defines the risk weight for reptiles
    @Override
    public int getRiskWeight() {
        return 3;
    }

    // Returns the skills required for reptile rescue
    @Override
    public List<RescueSkill> getRequiredSkills() {
        return List.of(RescueSkill.REPTILE_HANDLING);
    }
}
