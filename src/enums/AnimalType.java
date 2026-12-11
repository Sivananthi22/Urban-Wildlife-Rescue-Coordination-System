package enums;

import java.util.List;

// Bird, reptile and mammal have the same structure and only differ in their values,
// so they are enum constants and not subclasses.
// Each constant carries its own risk weight and the skills needed to rescue it.
public enum AnimalType {
    BIRD(2, List.of(RescueSkill.BIRD_HANDLING)),
    MAMMAL(3, List.of(RescueSkill.MAMMAL_HANDLING)),
    REPTILE(3, List.of(RescueSkill.REPTILE_HANDLING));

    private final int riskWeight;
    private final List<RescueSkill> requiredSkills;

    AnimalType(int riskWeight, List<RescueSkill> requiredSkills) {
        this.riskWeight = riskWeight;
        this.requiredSkills = requiredSkills;
    }

    public int getRiskWeight() {
        return riskWeight;
    }

    public List<RescueSkill> getRequiredSkills() {
        return requiredSkills;
    }
}
