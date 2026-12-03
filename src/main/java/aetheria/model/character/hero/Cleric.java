package aetheria.model.character.hero;

import aetheria.model.ability.Healer;
import aetheria.model.ability.SpellCaster;
import aetheria.model.character.Character;
import aetheria.model.character.Hero;
import aetheria.model.enums.HeroClass;
import aetheria.model.enums.HeroRace;
import aetheria.model.service.GameBalance;

/**
 * Cleric hero capable of healing allies and casting offensive spells.
 */
public class Cleric extends Hero implements SpellCaster, Healer {
    private static final String SKILL_NAME = "Healing Word";

    /**
     * Constructs a Cleric with class base stats and racial bonuses.
     *
     * @param name the hero's name
     * @param race the hero's race
     */
    public Cleric(String name, HeroRace race) {
        super(
                name,
                HeroClass.CLERIC,
                race,
                GameBalance.CLERIC_BASE_HP,
                GameBalance.CLERIC_BASE_ATK,
                GameBalance.CLERIC_BASE_DEF);
    }

    /**
     * Selects the skill action based on the target: heals if the target is a {@link Hero}
     * (including self), or casts an offensive spell against non-hero targets (monsters).
     *
     * @param target the target character
     * @return description of the heal or spell outcome
     */
    @Override
    public String useSkill(Character target) {
        if (target == null) {
            throw new IllegalArgumentException("Target must not be null.");
        }
        if (target == this || target instanceof Hero) {
            return healTarget(target);
        }
        return castSpell(target);
    }

    @Override
    protected void applyLevelUpGrowth() {
        increaseStats(
                GameBalance.CLERIC_GROWTH_HP,
                GameBalance.CLERIC_GROWTH_ATK,
                GameBalance.CLERIC_GROWTH_DEF);
    }

    @Override
    public String getSkillName() {
        return SKILL_NAME;
    }

    @Override
    public String castSpell(Character target) {
        if (target == null) {
            throw new IllegalArgumentException("Target must not be null.");
        }
        int rawPower = (int) Math.round(getAttackPower() * GameBalance.SPELL_SKILL_MULTIPLIER);
        int damage = dealDamage(target, rawPower);
        return getName() + " casts radiant " + SKILL_NAME + " on " + target.getName() + " for " + damage + " damage!";
    }

    @Override
    public String healTarget(Character target) {
        if (target == null) {
            throw new IllegalArgumentException("Target must not be null.");
        }
        int amount = Math.max(1, target.getMaxHp() * GameBalance.HEAL_SKILL_PERCENT / 100);
        int healed = target.heal(amount);
        return getName() + " casts " + SKILL_NAME + " and heals " + target.getName() + " for " + healed + " HP!";
    }
}
