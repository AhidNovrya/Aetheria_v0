package aetheria.model.character.hero;

import aetheria.model.ability.PhysicalSkillUser;
import aetheria.model.character.Character;
import aetheria.model.character.Hero;
import aetheria.model.enums.HeroClass;
import aetheria.model.enums.HeroRace;
import aetheria.model.service.GameBalance;

/**
 * Barbarian hero with high HP and fierce physical attacks.
 */
public class Barbarian extends Hero implements PhysicalSkillUser {
    private static final String SKILL_NAME = "Raging Strike";

    /**
     * Constructs a Barbarian with class base stats and racial bonuses.
     *
     * @param name the hero's name
     * @param race the hero's race
     */
    public Barbarian(String name, HeroRace race) {
        super(
                name,
                HeroClass.BARBARIAN,
                race,
                GameBalance.BARBARIAN_BASE_HP,
                GameBalance.BARBARIAN_BASE_ATK,
                GameBalance.BARBARIAN_BASE_DEF);
    }

    @Override
    public String useSkill(Character target) {
        return performPhysicalSkill(target);
    }

    @Override
    protected void applyLevelUpGrowth() {
        increaseStats(
                GameBalance.BARBARIAN_GROWTH_HP,
                GameBalance.BARBARIAN_GROWTH_ATK,
                GameBalance.BARBARIAN_GROWTH_DEF);
    }

    @Override
    public String getSkillName() {
        return SKILL_NAME;
    }

    @Override
    public String performPhysicalSkill(Character target) {
        if (target == null) {
            throw new IllegalArgumentException("Target must not be null.");
        }
        int rawPower = (int) Math.round(getAttackPower() * GameBalance.PHYSICAL_SKILL_MULTIPLIER);
        int damage = dealDamage(target, rawPower);
        return getName() + " unleashes " + SKILL_NAME + " on " + target.getName() + " for " + damage + " damage!";
    }
}
