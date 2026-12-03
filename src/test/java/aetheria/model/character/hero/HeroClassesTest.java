package aetheria.model.character.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aetheria.model.character.Character;
import aetheria.model.character.Hero;
import aetheria.model.enums.FormType;
import aetheria.model.enums.HeroRace;
import aetheria.model.service.GameBalance;
import org.junit.jupiter.api.Test;

class HeroClassesTest {

    private static class DummyTarget extends Character {
        DummyTarget(int hp, int atk, int def) {
            super("DummyMonster", hp, atk, def);
        }

        @Override
        public String useSkill(Character target) {
            return "Dummy";
        }
    }

    @Test
    void physicalHeroesUseSkillAndGrowOnLevelUp() {
        Hero[] heroes = {
                new Fighter("F", HeroRace.HUMAN),
                new Barbarian("B", HeroRace.DWARF),
                new Monk("M", HeroRace.ELF)
        };
        String[] expectedSkills = {"Power Strike", "Raging Strike", "Flurry of Blows"};

        for (int i = 0; i < heroes.length; i++) {
            Hero hero = heroes[i];
            assertEquals(expectedSkills[i], hero.getSkillName());

            DummyTarget target = new DummyTarget(200, 5, 2);
            String msg = hero.useSkill(target);
            assertFalse(msg.isBlank());
            assertTrue(target.getHp() < 200);

            int oldMaxHp = hero.getMaxHp();
            int oldAtk = hero.getAttackPower();
            hero.gainExp(GameBalance.expToNextLevel(1));
            assertTrue(hero.getMaxHp() > oldMaxHp);
            assertTrue(hero.getAttackPower() > oldAtk);
        }
    }

    @Test
    void hybridHeroesHealSelfAndDamageMonster() {
        Hero[] hybrids = {
                new Bard("Bard", HeroRace.HUMAN),
                new Cleric("Cleric", HeroRace.DWARF),
                new Druid("Druid", HeroRace.HUMAN)
        };
        String[] expectedSkills = {"Inspiring Tune", "Healing Word", "Wild Shape"};

        for (int i = 0; i < hybrids.length; i++) {
            Hero hero = hybrids[i];
            assertEquals(expectedSkills[i], hero.getSkillName());

            hero.takeDamage(20);
            int damagedHp = hero.getHp();
            String healMsg = hero.useSkill(hero);
            assertFalse(healMsg.isBlank());
            assertTrue(hero.getHp() > damagedHp);

            DummyTarget monster = new DummyTarget(200, 5, 2);
            String atkMsg = hero.useSkill(monster);
            assertFalse(atkMsg.isBlank());
            assertTrue(monster.getHp() < 200);

            int oldMaxHp = hero.getMaxHp();
            hero.gainExp(GameBalance.expToNextLevel(1));
            assertTrue(hero.getMaxHp() > oldMaxHp);
        }
    }

    @Test
    void druidTransformAndRevertFormFollowRulesWithoutStacking() {
        // Druid (base ATK 9, DEF 5) + HUMAN (+1 ATK, +1 DEF) => ATK 10, DEF 6
        Druid druid = new Druid("Sylva", HeroRace.HUMAN);
        assertEquals(FormType.NORMAL, druid.getForm());
        assertEquals(10, druid.getAttackPower());
        assertEquals(6, druid.getDefense());

        String transformMsg = druid.transform();
        assertFalse(transformMsg.isBlank());
        assertEquals(FormType.BEAST, druid.getForm());
        assertEquals(14, druid.getAttackPower()); // 10 + 40% (4)
        assertEquals(7, druid.getDefense());      // 6 + 20% (1, floored)

        // Second transform must not stack bonuses
        druid.transform();
        assertEquals(FormType.BEAST, druid.getForm());
        assertEquals(14, druid.getAttackPower());
        assertEquals(7, druid.getDefense());

        // Spells and heals still work while in BEAST form
        DummyTarget monster = new DummyTarget(100, 5, 2);
        assertFalse(druid.castSpell(monster).isBlank());
        assertTrue(monster.getHp() < 100);
        druid.takeDamage(10);
        assertFalse(druid.healTarget(druid).isBlank());
        assertTrue(druid.getHp() > druid.getMaxHp() - 10);

        String revertMsg = druid.revertForm();
        assertFalse(revertMsg.isBlank());
        assertEquals(FormType.NORMAL, druid.getForm());
        assertEquals(10, druid.getAttackPower());
        assertEquals(6, druid.getDefense());
    }
}
