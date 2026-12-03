package aetheria.model.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aetheria.exception.InsufficientGoldException;
import aetheria.exception.InventoryFullException;
import aetheria.exception.ItemNotFoundException;
import aetheria.model.enums.HeroClass;
import aetheria.model.enums.HeroRace;
import aetheria.model.item.Item;
import aetheria.model.item.Potion;
import aetheria.model.item.Weapon;
import aetheria.model.service.GameBalance;
import java.util.List;
import org.junit.jupiter.api.Test;

class HeroTest {

    private static class DummyHero extends Hero {
        DummyHero(String name, HeroRace race) {
            super(name, HeroClass.FIGHTER, race, 50, 10, 5);
        }

        @Override
        public String getSkillName() {
            return "Test Strike";
        }

        @Override
        protected void applyLevelUpGrowth() {
            increaseStats(10, 2, 1);
        }

        @Override
        public String useSkill(Character target) {
            return "Skill used";
        }
    }

    @Test
    void raceBonusesAppliedOnceInConstructorAndInventoryStartsEmpty() {
        DummyHero elf = new DummyHero("Aria", HeroRace.ELF);
        assertEquals(50 + HeroRace.ELF.getBonusHp(), elf.getMaxHp());
        assertEquals(elf.getMaxHp(), elf.getHp());
        assertEquals(10 + HeroRace.ELF.getBonusAttack(), elf.getAttackPower());
        assertEquals(5 + HeroRace.ELF.getBonusDefense(), elf.getDefense());
        assertTrue(elf.getItems().isEmpty());
    }

    @Test
    void gainExpCanLevelUpMultipleTimesAndRestoresFullHp() {
        DummyHero hero = new DummyHero("Kael", HeroRace.HUMAN);
        hero.takeDamage(25);
        assertTrue(hero.getHp() < hero.getMaxHp());

        // Level 1 -> 2 needs 50 EXP, Level 2 -> 3 needs 100 EXP (total 150)
        int needed = GameBalance.expToNextLevel(1) + GameBalance.expToNextLevel(2);
        int gained = hero.gainExp(needed + 20);

        assertEquals(2, gained);
        assertEquals(3, hero.getLevel());
        assertEquals(20, hero.getExp());
        assertEquals(GameBalance.expToNextLevel(3), hero.getExpToNextLevel());
        assertEquals(hero.getMaxHp(), hero.getHp());
        assertEquals(50 + HeroRace.HUMAN.getBonusHp() + 20, hero.getMaxHp());
    }

    @Test
    void goldValidationAndInsufficientGoldException() throws InsufficientGoldException {
        DummyHero hero = new DummyHero("Kael", HeroRace.DWARF);
        assertThrows(IllegalArgumentException.class, () -> hero.addGold(0));
        assertThrows(IllegalArgumentException.class, () -> hero.addGold(-10));
        assertThrows(IllegalArgumentException.class, () -> hero.spendGold(0));

        hero.addGold(50);
        hero.spendGold(30);
        assertEquals(20, hero.getGold());

        assertThrows(InsufficientGoldException.class, () -> hero.spendGold(25));
        assertEquals(20, hero.getGold());
    }

    @Test
    void weaponBonusIncludedInGetAttackPowerAndUnmodifiableItemsList()
            throws InventoryFullException, ItemNotFoundException {
        DummyHero hero = new DummyHero("Kael", HeroRace.HUMAN);
        int baseAtk = hero.getAttackPower();

        Weapon sword = new Weapon("Iron Sword", 5);
        hero.addItem(sword);
        hero.equipWeapon(sword);
        assertEquals(baseAtk + 5, hero.getAttackPower());

        List<Item> items = hero.getItems();
        assertThrows(UnsupportedOperationException.class, () -> items.add(new Potion("Small", 10)));
    }

    @Test
    void useItemConsumesPotionAndThrowsWhenMissing()
            throws InventoryFullException, ItemNotFoundException {
        DummyHero hero = new DummyHero("Kael", HeroRace.HUMAN);
        hero.takeDamage(20);
        Potion potion = new Potion("Health Potion", 15);
        hero.addItem(potion);

        hero.useItem(potion);
        assertTrue(hero.getItems().isEmpty());
        assertEquals(hero.getMaxHp() - 5, hero.getHp());

        assertThrows(ItemNotFoundException.class, () -> hero.useItem(potion));
    }
}
