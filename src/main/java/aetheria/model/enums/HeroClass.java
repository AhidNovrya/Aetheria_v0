package aetheria.model.enums;

/**
 * Represents the playable hero classes in Aetheria.
 */
public enum HeroClass {
    BARBARIAN("Barbarian", "Fierce warrior who channels rage into devastating physical strikes."),
    BARD("Bard", "Charismatic performer who weaves magic to heal allies and harm foes."),
    CLERIC("Cleric", "Devout healer who mends wounds and channels radiant spells."),
    DRUID("Druid", "Guardian of nature capable of casting spells, healing, and shapeshifting."),
    FIGHTER("Fighter", "Disciplined martial combatant skilled with weapons and heavy strikes."),
    MONK("Monk", "Agile martial artist who overwhelms enemies with rapid blows."),
    PALADIN("Paladin", "Holy knight combining martial prowess with divine magic."),
    RANGER("Ranger", "Sharp-eyed tracker blending ranged precision with nature magic."),
    ROGUE("Rogue", "Cunning skirmisher who exploits openings and inflicts status effects."),
    SORCERER("Sorcerer", "Innate arcane caster wielding volatile elemental magic."),
    WARLOCK("Warlock", "Pact-bound caster who blasts foes and drains their life force."),
    WIZARD("Wizard", "Scholarly mage commanding destructive spells and arcane afflictions.");

    private final String displayName;
    private final String description;

    HeroClass(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Returns the human-readable name of this hero class.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns a short description of this hero class.
     *
     * @return the class description
     */
    public String getDescription() {
        return description;
    }
}
