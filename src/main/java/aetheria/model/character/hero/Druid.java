package aetheria.model.character.hero;

import aetheria.model.ability.Healer;
import aetheria.model.ability.Shapeshifter;
import aetheria.model.ability.SpellCaster;
import aetheria.model.character.Character;
import aetheria.model.character.Hero;
import aetheria.model.enums.FormType;
import aetheria.model.enums.HeroClass;
import aetheria.model.enums.HeroRace;
import aetheria.model.service.GameBalance;

/**
 * Druid hero combining spellcasting, healing, and Beast form shapeshifting.
 */
public class Druid extends Hero implements SpellCaster, Healer, Shapeshifter {
    private static final String SKILL_NAME = "Wild Shape";

    /**
     * Constructs a Druid with class base stats and racial bonuses.
     *
     * @param name the hero's name
     * @param race the hero's race
     */
    public Druid(String name, HeroRace race) {
        super(
                name,
                HeroClass.DRUID,
                race,
                GameBalance.DRUID_BASE_HP,
                GameBalance.DRUID_BASE_ATK,
                GameBalance.DRUID_BASE_DEF);
    }

    /**
     * Selects the skill action based on the target: heals if the target is a {@link Hero}
     * (including self), or casts an offensive spell against non-hero targets (monsters).
     * Shapeshifting is invoked separately via {@link #transform()} and {@link #revertForm()}.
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
                GameBalance.DRUID_GROWTH_HP,
                GameBalance.DRUID_GROWTH_ATK,
                GameBalance.DRUID_GROWTH_DEF);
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
        return getName() + " channels nature magic at " + target.getName() + " for " + damage + " damage!";
    }

    @Override
    public String healTarget(Character target) {
        if (target == null) {
            throw new IllegalArgumentException("Target must not be null.");
        }
        int amount = Math.max(1, target.getMaxHp() * GameBalance.HEAL_SKILL_PERCENT / 100);
        int healed = target.heal(amount);
        return getName() + " mends " + target.getName() + " for " + healed + " HP!";
    }

    /**
     * Transforms the Druid into {@link FormType#BEAST}, granting percentage bonuses calculated
     * from Normal-form stats (the effective attack includes any equipped weapon bonus, by design). Calling while already in Beast form does not stack bonuses.
     *
     * @return description of the transformation
     */
    @Override
    public String transform() {
        if (getForm() == FormType.BEAST) {
            return getName() + " is already in Beast form.";
        }
        int atkBonus = getAttackPower() * GameBalance.BEAST_ATTACK_BONUS_PERCENT / 100;
        int defBonus = getDefense() * GameBalance.BEAST_DEFENSE_BONUS_PERCENT / 100;
        setForm(FormType.BEAST, atkBonus, defBonus);
        return getName() + " transforms into Beast form (+" + atkBonus + " ATK, +" + defBonus + " DEF)!";
    }

    /**
     * Reverts the Druid back to {@link FormType#NORMAL} and removes form bonuses.
     *
     * @return description of reverting form
     */
    @Override
    public String revertForm() {
        if (getForm() == FormType.NORMAL) {
            return getName() + " is already in Normal form.";
        }
        setForm(FormType.NORMAL, 0, 0);
        return getName() + " reverts to Normal form.";
    }
}
