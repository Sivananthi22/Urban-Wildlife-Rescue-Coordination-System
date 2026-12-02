
package model;

import enums.AnimalCondition;
import enums.AnimalType;
import enums.RescueSkill;

import java.util.List;

public class Bird extends Animal {

    // Constructor
    Bird(AnimalCondition condition) {
        super(AnimalType.BIRD, condition);
    }

    // Defines the risk weight for birds
    @Override
    public int getRiskWeight() {
        return 2;
    }

    // Returns the skills required for bird rescue
    @Override
    public List<RescueSkill> getRequiredSkills() {
        return List.of(RescueSkill.BIRD_HANDLING);
    }
}

