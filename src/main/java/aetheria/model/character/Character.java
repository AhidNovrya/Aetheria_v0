package aetheria.model.character;

import aetheria.model.ability.Damageable;
import aetheria.model.enums.FormType;
import aetheria.model.enums.StatusType;
import aetheria.model.service.GameBalance;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Base abstract class for all combatants (heroes and monsters) in Aetheria.
 */
public abstract class Character implements Damageable {
    private final String name;
    private int hp;
    private int maxHp;
    private int attackPower;
    private int defense;
    private final EnumMap<StatusType, Integer> statuses;
    private FormType form;
    private int formAttackBonus;
    private int formDefenseBonus;

    /**
     * Constructs a new character with validated base stats.
     *
     * @param name the character's non-blank name
     * @param hp   the starting and maximum HP (must be positive)
     * @param atk  the base attack power (must be non-negative)
     * @param def  the base defense (must be non-negative)
     */
    protected Character(String name, int hp, int atk, int def) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Character name must not be null or blank.");
        }
        if (hp <= 0) {
            throw new IllegalArgumentException("HP must be positive.");
        }
        if (atk < 0) {
            throw new IllegalArgumentException("Attack power must not be negative.");
        }
        if (def < 0) {
            throw new IllegalArgumentException("Defense must not be negative.");
        }
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.attackPower = atk;
        this.defense = def;
        this.statuses = new EnumMap<>(StatusType.class);
        this.form = FormType.NORMAL;
        this.formAttackBonus = 0;
        this.formDefenseBonus = 0;
    }

    /**
     * Returns the character's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the current HP.
     *
     * @return current HP
     */
    public int getHp() {
        return hp;
    }

    /**
     * Returns the maximum HP.
     *
     * @return maximum HP
     */
    public int getMaxHp() {
        return maxHp;
    }

    /**
     * Returns the effective attack power including form bonuses.
     *
     * @return effective attack power
     */
    public int getAttackPower() {
        return attackPower + formAttackBonus;
    }

    /**
     * Returns the effective defense including form bonuses.
     *
     * @return effective defense
     */
    public int getDefense() {
        return defense + formDefenseBonus;
    }

    /**
     * Checks whether the character is still alive.
     *
     * @return {@code true} if HP is greater than 0
     */
    @Override
    public boolean isAlive() {
        return hp > 0;
    }

    /**
     * Performs a basic attack against the target using {@link #getAttackPower()}.
     *
     * @param target the target character
     * @return actual damage dealt to the target
     */
    public int attack(Character target) {
        return dealDamage(target, getAttackPower());
    }

    /**
     * Applies incoming damage to this character, clamped at 0 HP.
     *
     * @param damage the damage amount (must be non-negative)
     * @return actual damage taken
     */
    @Override
    public int takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("Damage must not be negative.");
        }
        int actualDamage = Math.min(hp, damage);
        hp -= actualDamage;
        return actualDamage;
    }

    /**
     * Restores HP up to {@link #getMaxHp()}.
     *
     * @param amount the amount to heal (must be non-negative)
     * @return actual HP recovered
     */
    public int heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Heal amount must not be negative.");
        }
        int actualHeal = Math.min(maxHp - hp, amount);
        hp += actualHeal;
        return actualHeal;
    }

    /**
     * Calculates mitigated damage using {@link GameBalance#calculateDamage(int, int)} and applies it to the target.
     *
     * @param target   the target character
     * @param rawPower the raw offensive power before defense mitigation
     * @return actual damage dealt
     */
    protected int dealDamage(Character target, int rawPower) {
        if (target == null) {
            throw new IllegalArgumentException("Target must not be null.");
        }
        int damage = GameBalance.calculateDamage(rawPower, target.getDefense());
        return target.takeDamage(damage);
    }

    /**
     * Permanently increases base stats (max HP, current HP, attack power, and defense).
     *
     * @param hp  HP increase (must be non-negative)
     * @param atk attack power increase (must be non-negative)
     * @param def defense increase (must be non-negative)
     */
    protected void increaseStats(int hp, int atk, int def) {
        if (hp < 0 || atk < 0 || def < 0) {
            throw new IllegalArgumentException("Stat increases must not be negative.");
        }
        this.maxHp += hp;
        this.hp = Math.min(this.maxHp, this.hp + hp);
        this.attackPower += atk;
        this.defense += def;
    }

    /**
     * Executes this character's primary skill against the given target.
     *
     * @param target the target character
     * @return a description of the skill outcome
     */
    public abstract String useSkill(Character target);

    /**
     * Applies a status effect for the given duration without stacking; only a longer duration overwrites.
     *
     * @param type  the status type
     * @param turns duration in turns (must be positive)
     */
    public void addStatus(StatusType type, int turns) {
        if (type == null) {
            throw new IllegalArgumentException("Status type must not be null.");
        }
        if (turns <= 0) {
            throw new IllegalArgumentException("Status duration must be positive.");
        }
        statuses.merge(type, turns, Math::max);
    }

    /**
     * Checks whether this character currently has the specified status effect.
     *
     * @param type the status type
     * @return {@code true} if active
     */
    public boolean hasStatus(StatusType type) {
        return type != null && statuses.getOrDefault(type, 0) > 0;
    }

    /**
     * Processes active status effects for one turn, applying fixed damage and decrementing durations.
     *
     * @return total damage taken from status effects this turn
     */
    public int tickStatusEffects() {
        int totalDamage = 0;
        Iterator<Map.Entry<StatusType, Integer>> iterator = statuses.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<StatusType, Integer> entry = iterator.next();
            StatusType type = entry.getKey();
            if (type == StatusType.BURN) {
                totalDamage += takeDamage(GameBalance.BURN_DAMAGE);
            } else if (type == StatusType.POISON) {
                totalDamage += takeDamage(GameBalance.POISON_DAMAGE);
            }
            int remaining = entry.getValue() - 1;
            if (remaining <= 0) {
                iterator.remove();
            } else {
                entry.setValue(remaining);
            }
        }
        return totalDamage;
    }

    /**
     * Clears all temporary battle statuses and resets form back to {@link FormType#NORMAL}.
     */
    public void clearBattleEffects() {
        statuses.clear();
        this.form = FormType.NORMAL;
        this.formAttackBonus = 0;
        this.formDefenseBonus = 0;
    }

    /**
     * Returns the current form of this character.
     *
     * @return the current form
     */
    public FormType getForm() {
        return form;
    }

    /**
     * Sets the character's current form and associated stat bonuses.
     *
     * @param form     the new form
     * @param atkBonus attack bonus granted by the form
     * @param defBonus defense bonus granted by the form
     */
    protected void setForm(FormType form, int atkBonus, int defBonus) {
        if (form == null) {
            throw new IllegalArgumentException("Form must not be null.");
        }
        this.form = form;
        this.formAttackBonus = atkBonus;
        this.formDefenseBonus = defBonus;
    }
}
