package aetheria.model.service;

import aetheria.exception.InventoryFullException;
import aetheria.model.character.Hero;
import aetheria.model.character.hero.Barbarian;
import aetheria.model.character.hero.Bard;
import aetheria.model.character.hero.Cleric;
import aetheria.model.character.hero.Druid;
import aetheria.model.character.hero.Fighter;
import aetheria.model.character.hero.Monk;
import aetheria.model.enums.HeroClass;
import aetheria.model.enums.HeroRace;
import aetheria.model.item.Potion;
import java.util.EnumMap;
import java.util.function.BiFunction;

/**
 * Static factory for creating playable {@link Hero} instances and equipping their starting potions.
 */
public final class HeroFactory {
    private static final EnumMap<HeroClass, BiFunction<String, HeroRace, Hero>> REGISTRY =
            new EnumMap<>(HeroClass.class);

    static {
        REGISTRY.put(HeroClass.BARBARIAN, Barbarian::new);
        REGISTRY.put(HeroClass.BARD, Bard::new);
        REGISTRY.put(HeroClass.CLERIC, Cleric::new);
        REGISTRY.put(HeroClass.DRUID, Druid::new);
        REGISTRY.put(HeroClass.FIGHTER, Fighter::new);
        REGISTRY.put(HeroClass.MONK, Monk::new);
    }

    private HeroFactory() {
    }

    /**
     * Creates a new hero of the requested class and race, then adds starting potions to their inventory.
     *
     * @param type the hero class
     * @param name the hero's non-blank name
     * @param race the hero's race
     * @return the newly created hero
     * @throws IllegalArgumentException if any argument is null, the name is blank, or the class is not registered
     * @throws IllegalStateException    if starting potions cannot fit in a new hero's inventory
     */
    public static Hero create(HeroClass type, String name, HeroRace race) {
        if (type == null) {
            throw new IllegalArgumentException("Hero class must not be null.");
        }
        if (race == null) {
            throw new IllegalArgumentException("Hero race must not be null.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Hero name must not be null or blank.");
        }
        BiFunction<String, HeroRace, Hero> creator = REGISTRY.get(type);
        if (creator == null) {
            throw new IllegalArgumentException("Hero class not supported: " + type);
        }
        Hero hero = creator.apply(name, race);
        for (int i = 0; i < GameBalance.STARTING_POTIONS; i++) {
            try {
                hero.addItem(new Potion("Health Potion", GameBalance.STARTING_POTION_HEAL)); // TODO(confirm-lutfi)
            } catch (InventoryFullException e) {
                throw new IllegalStateException("Starting inventory cannot hold initial potions.", e);
            }
        }
        return hero;
    }
}
