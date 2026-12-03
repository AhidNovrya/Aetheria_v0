package aetheria.model.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
import org.junit.jupiter.api.Test;

class HeroFactoryTest {

    @Test
    void registeredClassesCreateExpectedTypesWithStartingPotions() {
        assertHeroCreated(HeroClass.BARBARIAN, Barbarian.class);
        assertHeroCreated(HeroClass.BARD, Bard.class);
        assertHeroCreated(HeroClass.CLERIC, Cleric.class);
        assertHeroCreated(HeroClass.DRUID, Druid.class);
        assertHeroCreated(HeroClass.FIGHTER, Fighter.class);
        assertHeroCreated(HeroClass.MONK, Monk.class);
    }

    private void assertHeroCreated(HeroClass heroClass, Class<? extends Hero> expectedType) {
        Hero hero = HeroFactory.create(heroClass, "Tester", HeroRace.HUMAN);
        assertInstanceOf(expectedType, hero);
        assertEquals(heroClass, hero.getHeroClass());
        assertEquals(HeroRace.HUMAN, hero.getRace());
        assertEquals(GameBalance.STARTING_POTIONS, hero.getItems().size());
        hero.getItems().forEach(item -> assertInstanceOf(Potion.class, item));
    }

    @Test
    void invalidArgumentsOrUnsupportedClassThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> HeroFactory.create(null, "A", HeroRace.HUMAN));
        assertThrows(IllegalArgumentException.class, () -> HeroFactory.create(HeroClass.FIGHTER, null, HeroRace.HUMAN));
        assertThrows(IllegalArgumentException.class, () -> HeroFactory.create(HeroClass.FIGHTER, "  ", HeroRace.HUMAN));
        assertThrows(IllegalArgumentException.class, () -> HeroFactory.create(HeroClass.FIGHTER, "A", null));
        assertThrows(IllegalArgumentException.class,
                () -> HeroFactory.create(HeroClass.WIZARD, "Merlin", HeroRace.ELF));
    }
}
