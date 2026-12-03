package aetheria.model.character.hero;

import aetheria.model.ability.PhysicalSkillUser;
import aetheria.model.character.Character;
import aetheria.model.character.Hero;
import aetheria.model.enums.HeroClass;
import aetheria.model.enums.HeroRace;
import aetheria.model.service.GameBalance;

/**
 * Fighter hero specializing in disciplined physical combat and heavy strikes.
 */
public class Fighter extends Hero implements PhysicalSkillUser {
    private static final String SKILL_NAME = "Power Strike";

    /**
     * Constructs a Fighter with class base stats and racial bonuses.
     *
     * @param name the hero's name
     * @param race the hero's race
     */
    public Fighter(String name, HeroRace race) {
        super(
                name,
                HeroClass.FIGHTER,
                race,
                GameBalance.FIGHTER_BASE_HP,
                GameBalance.FIGHTER_BASE_ATK,
                GameBalance.FIGHTER_BASE_DEF);
    }

    @Override
    public String useSkill(Character target) {
        return performPhysicalSkill(target);
    }

    @Override
    protected void applyLevelUpGrowth() {
        increaseStats(
                GameBalance.FIGHTER_GROWTH_HP,
                GameBalance.FIGHTER_GROWTH_ATK,
                GameBalance.FIGHTER_GROWTH_DEF);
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
        return getName() + " uses " + SKILL_NAME + " on " + target.getName() + " for " + damage + " damage!";
    }
}
