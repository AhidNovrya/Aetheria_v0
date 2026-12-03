package aetheria.model.service;

// STUB: milik Bersama, akan diganti
public final class GameBalance {
    public static final int BASE_EXP_PER_LEVEL = 50; // TODO(balance)
    public static final int MAX_INVENTORY_SIZE = 10; // TODO(balance)
    public static final int MIN_DAMAGE = 1; // TODO(balance)
    public static final int BURN_DAMAGE = 3; // TODO(balance)
    public static final int POISON_DAMAGE = 2; // TODO(balance)
    public static final int STATUS_DURATION = 3; // TODO(balance)
    public static final double MONSTER_SKILL_CHANCE = 0.3;
    public static final int STARTING_POTIONS = 2; // TODO(balance)
    public static final int STARTING_POTION_HEAL = 30; // TODO(balance)
    public static final int BEAST_ATTACK_BONUS_PERCENT = 40;
    public static final int BEAST_DEFENSE_BONUS_PERCENT = 20;

    // Hero base stats and per-level growth (Ahid's 6 heroes) // TODO(balance)
    public static final int BARBARIAN_BASE_HP = 70;
    public static final int BARBARIAN_BASE_ATK = 12;
    public static final int BARBARIAN_BASE_DEF = 3;
    public static final int BARBARIAN_GROWTH_HP = 11;
    public static final int BARBARIAN_GROWTH_ATK = 3;
    public static final int BARBARIAN_GROWTH_DEF = 1;

    public static final int BARD_BASE_HP = 50;
    public static final int BARD_BASE_ATK = 8;
    public static final int BARD_BASE_DEF = 4;
    public static final int BARD_GROWTH_HP = 7;
    public static final int BARD_GROWTH_ATK = 2;
    public static final int BARD_GROWTH_DEF = 1;

    public static final int CLERIC_BASE_HP = 55;
    public static final int CLERIC_BASE_ATK = 7;
    public static final int CLERIC_BASE_DEF = 7;
    public static final int CLERIC_GROWTH_HP = 8;
    public static final int CLERIC_GROWTH_ATK = 1;
    public static final int CLERIC_GROWTH_DEF = 2;

    public static final int DRUID_BASE_HP = 55;
    public static final int DRUID_BASE_ATK = 9;
    public static final int DRUID_BASE_DEF = 5;
    public static final int DRUID_GROWTH_HP = 8;
    public static final int DRUID_GROWTH_ATK = 2;
    public static final int DRUID_GROWTH_DEF = 1;

    public static final int FIGHTER_BASE_HP = 65;
    public static final int FIGHTER_BASE_ATK = 11;
    public static final int FIGHTER_BASE_DEF = 6;
    public static final int FIGHTER_GROWTH_HP = 10;
    public static final int FIGHTER_GROWTH_ATK = 2;
    public static final int FIGHTER_GROWTH_DEF = 2;

    public static final int MONK_BASE_HP = 55;
    public static final int MONK_BASE_ATK = 12;
    public static final int MONK_BASE_DEF = 4;
    public static final int MONK_GROWTH_HP = 8;
    public static final int MONK_GROWTH_ATK = 3;
    public static final int MONK_GROWTH_DEF = 1;

    // Skill multipliers / heal percentages // TODO(balance)
    public static final double PHYSICAL_SKILL_MULTIPLIER = 1.75;
    public static final double SPELL_SKILL_MULTIPLIER = 1.5;
    public static final int HEAL_SKILL_PERCENT = 35;

    private GameBalance() {
    }

    public static int calculateDamage(int attack, int defense) {
        return Math.max(MIN_DAMAGE, attack - defense);
    }

    public static int expToNextLevel(int level) {
        return BASE_EXP_PER_LEVEL * level;
    }
}
