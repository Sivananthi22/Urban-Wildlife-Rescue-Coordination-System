package model;

import enums.AnimalCondition;
import enums.AnimalType;
import enums.RescueSkill;

import java.util.List;

public class Animal {

    // Details of the animal that needs to be rescued
    private AnimalType animalType;
    private AnimalCondition condition;

    // Constructor
    // Package-private because RescueIncident creates the Animal object
    Animal(AnimalType animalType, AnimalCondition condition) {
        this.animalType = animalType;
        this.condition = condition;
    }

    // Returns the animal category
    public AnimalType getAnimalType() {
        return animalType;
    }

    // Returns the animal's rescue condition
    public AnimalCondition getCondition() {
        return condition;
    }

    // The risk weight and the skills come from the animal type (enum)
    public int getRiskWeight() {
        return animalType.getRiskWeight();
    }

    public List<RescueSkill> getRequiredSkills() {
        return animalType.getRequiredSkills();
    }
}
