
package model;

import enums.AnimalType;
import enums.AnimalCondition;
import enums.RescueSkill;

import java.util.List;

public abstract class Animal {

    // Common attributes shared by all animal categories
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

    // Each animal category defines its own risk weight
    public abstract int getRiskWeight();

    // Each animal category defines the skills required for rescue
    public abstract List<RescueSkill> getRequiredSkills();
}
