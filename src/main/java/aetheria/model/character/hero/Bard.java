package aetheria.model.character.hero;

import aetheria.model.ability.Healer;
import aetheria.model.ability.SpellCaster;
import aetheria.model.character.Character;
import aetheria.model.character.Hero;
import aetheria.model.enums.HeroClass;
import aetheria.model.enums.HeroRace;
import aetheria.model.service.GameBalance;

/**
 * Bard hero capable of inspiring allies with healing melodies or harming enemies with sonic magic.
 */
public class Bard extends Hero implements SpellCaster, Healer {
    private static final String SKILL_NAME = "Inspiring Tune";

    /**
     * Constructs a Bard with class base stats and racial bonuses.
     *
     * @param name the hero's name
     * @param race the hero's race
     */
    public Bard(String name, HeroRace race) {
        super(
                name,
                HeroClass.BARD,
                race,
                GameBalance.BARD_BASE_HP,
                GameBalance.BARD_BASE_ATK,
                GameBalance.BARD_BASE_DEF);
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
                GameBalance.BARD_GROWTH_HP,
                GameBalance.BARD_GROWTH_ATK,
                GameBalance.BARD_GROWTH_DEF);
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
        return getName() + " plays " + SKILL_NAME + " to strike " + target.getName() + " for " + damage + " damage!";
    }

    @Override
    public String healTarget(Character target) {
        if (target == null) {
            throw new IllegalArgumentException("Target must not be null.");
        }
        int amount = Math.max(1, target.getMaxHp() * GameBalance.HEAL_SKILL_PERCENT / 100);
        int healed = target.heal(amount);
        return getName() + " plays " + SKILL_NAME + " and heals " + target.getName() + " for " + healed + " HP!";
    }
}
