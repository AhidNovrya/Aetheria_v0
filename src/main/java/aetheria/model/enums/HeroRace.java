package aetheria.model.enums;

/**
 * Represents the playable hero races and their one-time starting stat bonuses.
 */
public enum HeroRace {
    // TODO(balance): Confirm final race bonus values with the team.
    HUMAN(6, 1, 1),
    ELF(4, 2, 0),
    DWARF(8, 0, 2);

    private final int bonusHp;
    private final int bonusAttack;
    private final int bonusDefense;

    HeroRace(int hp, int atk, int def) {
        this.bonusHp = hp;
        this.bonusAttack = atk;
        this.bonusDefense = def;
    }

    /**
     * Returns the formatted display name of this race.
     *
     * @return the display name
     */
    public String getDisplayName() {
        String lower = name().toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    /**
     * Returns the starting HP bonus granted by this race.
     *
     * @return the HP bonus
     */
    public int getBonusHp() {
        return bonusHp;
    }

    /**
     * Returns the starting attack power bonus granted by this race.
     *
     * @return the attack bonus
     */
    public int getBonusAttack() {
        return bonusAttack;
    }

    /**
     * Returns the starting defense bonus granted by this race.
     *
     * @return the defense bonus
     */
    public int getBonusDefense() {
        return bonusDefense;
    }
}
